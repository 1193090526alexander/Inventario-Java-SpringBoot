package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.DetalleDespachoEntity;
import com.helmer.inventario.DetalleDespachoLoteEntity;
import com.helmer.inventario.DetalleDespachoLoteRepository;
import com.helmer.inventario.DetalleDespachoRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.EstadoDetalleDespacho;
import com.helmer.inventario.KardexEntity;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.domain.AsignarLoteComando;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.AsignarLoteADetalleUseCase;
import com.helmer.inventario.validator.despacho.DespachoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Paso 3: reparte un DetalleDespacho entre uno o varios lotes de Kardex.
 * Puede llamarse varias veces para el mismo detalle (cada llamada agrega una
 * fila de DetalleDespachoLote) hasta que cantidadpendiente llegue a 0.
 */
@Service
public class AsignarLoteADetalleUseCaseImpl implements AsignarLoteADetalleUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(AsignarLoteADetalleUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final DetalleDespachoRepository detalleDespachoRepository;
    private final KardexRepository kardexRepository;
    private final DetalleDespachoLoteRepository detalleDespachoLoteRepository;
    private final DespachoValidator despachoValidator;

    public AsignarLoteADetalleUseCaseImpl(
            DespachoRepository despachoRepository,
            DetalleDespachoRepository detalleDespachoRepository,
            KardexRepository kardexRepository,
            DetalleDespachoLoteRepository detalleDespachoLoteRepository,
            DespachoValidator despachoValidator) {
        this.despachoRepository = despachoRepository;
        this.detalleDespachoRepository = detalleDespachoRepository;
        this.kardexRepository = kardexRepository;
        this.detalleDespachoLoteRepository = detalleDespachoLoteRepository;
        this.despachoValidator = despachoValidator;
    }

    @Override
    @Transactional
    public String execute(AsignarLoteComando comando) {
        try {
            DespachoEntity despacho = despachoRepository.findById(comando.getIdespacho())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un despacho con id: " + comando.getIdespacho(),
                            "El despacho indicado no existe"
                    ));
            despachoValidator.validarEstadoActual(despacho, EstadoDespacho.EN_PREPARACION);

            DetalleDespachoEntity detalle = detalleDespachoRepository.findById(comando.getIddetalledespacho())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un detalle de despacho con id: " + comando.getIddetalledespacho(),
                            "El detalle indicado no existe"
                    ));
            if (!detalle.getDespacho().getIdespacho().equals(despacho.getIdespacho())) {
                throw ServiceCustomException.createBusinessException(
                        "El detalle " + detalle.getIddetalledespacho() + " no pertenece al despacho " + despacho.getIdespacho(),
                        "Ese producto no pertenece a este despacho"
                );
            }

            KardexEntity kardex = kardexRepository.findById(comando.getIdkardex())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un kardex con id: " + comando.getIdkardex(),
                            "El lote indicado no existe"
                    ));

            despachoValidator.validarLote(detalle, kardex, comando.getCantidadasignada());

            DetalleDespachoLoteEntity loteEntity = new DetalleDespachoLoteEntity();
            loteEntity.setDespacho(despacho);
            loteEntity.setDetalleDespacho(detalle);
            loteEntity.setKardex(kardex);
            loteEntity.setCantidadasignada(comando.getCantidadasignada());
            loteEntity.setEmpresa(despacho.getEmpresa());
            detalleDespachoLoteRepository.save(loteEntity);

            detalle.setCantidadpendiente(detalle.getCantidadpendiente() - comando.getCantidadasignada());
            if (detalle.getEstado() == EstadoDetalleDespacho.PENDIENTE) {
                detalle.setEstado(EstadoDetalleDespacho.EMPACANDO);
            }
            detalleDespachoRepository.save(detalle);

            recalcularTotalPendiente(despacho);
            despachoRepository.save(despacho);

            return "Lote " + kardex.getLote() + " asignado al detalle del despacho " + despacho.getIdespacho();
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado asignando lote al detalle {}", comando.getIddetalledespacho(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró asignar el lote. Por favor intente nuevamente");
        }
    }

    private void recalcularTotalPendiente(DespachoEntity despacho) {
        int totalPendiente = despacho.getDetalles().stream().mapToInt(DetalleDespachoEntity::getCantidadpendiente).sum();
        despacho.setCantidadtotalpendiente(totalPendiente);
    }
}
