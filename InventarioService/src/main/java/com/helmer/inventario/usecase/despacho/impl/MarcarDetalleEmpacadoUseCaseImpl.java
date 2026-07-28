package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.DetalleDespachoEntity;
import com.helmer.inventario.DetalleDespachoRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.EstadoDetalleDespacho;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.HistorialDespachoRegistrador;
import com.helmer.inventario.usecase.despacho.MarcarDetalleEmpacadoUseCase;
import com.helmer.inventario.validator.despacho.DespachoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Paso 4: el operario marca (o desmarca) el checkbox "producto empacado".
 * Exige que ya no quede cantidad pendiente por asignar a lote. Cuando TODOS
 * los detalles del despacho quedan EMPACADO, el despacho pasa solo a
 * EN_VALIDACION (regla del enunciado: "esto cambiará el estado del detalle,
 * y de ahí pasa a validación").
 */
@Service
public class MarcarDetalleEmpacadoUseCaseImpl implements MarcarDetalleEmpacadoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(MarcarDetalleEmpacadoUseCaseImpl.class);

    private final DetalleDespachoRepository detalleDespachoRepository;
    private final DespachoRepository despachoRepository;
    private final DespachoValidator despachoValidator;
    private final HistorialDespachoRegistrador historialDespachoRegistrador;

    public MarcarDetalleEmpacadoUseCaseImpl(
            DetalleDespachoRepository detalleDespachoRepository,
            DespachoRepository despachoRepository,
            DespachoValidator despachoValidator,
            HistorialDespachoRegistrador historialDespachoRegistrador) {
        this.detalleDespachoRepository = detalleDespachoRepository;
        this.despachoRepository = despachoRepository;
        this.despachoValidator = despachoValidator;
        this.historialDespachoRegistrador = historialDespachoRegistrador;
    }

    @Override
    @Transactional
    public String execute(UUID iddetalledespacho, boolean empacado, String usuario) {
        try {
            DetalleDespachoEntity detalle = detalleDespachoRepository.findById(iddetalledespacho)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un detalle de despacho con id: " + iddetalledespacho,
                            "El detalle indicado no existe"
                    ));
            DespachoEntity despacho = detalle.getDespacho();
            despachoValidator.validarEstadoActual(despacho, EstadoDespacho.EN_PREPARACION);

            if (empacado) {
                if (detalle.getCantidadpendiente() > 0) {
                    throw ServiceCustomException.createBusinessException(
                            "El detalle " + iddetalledespacho + " todavía tiene " + detalle.getCantidadpendiente() + " unidades sin asignar a lote",
                            "Debe asignar todos los lotes de este producto antes de marcarlo como empacado"
                    );
                }
                detalle.setEstado(EstadoDetalleDespacho.EMPACADO);
            } else {
                detalle.setEstado(EstadoDetalleDespacho.EMPACANDO);
            }
            detalleDespachoRepository.save(detalle);

            boolean todosEmpacados = !detalleDespachoRepository.existsByDespachoIdespachoAndEstadoNot(
                    despacho.getIdespacho(), EstadoDetalleDespacho.EMPACADO);
            if (empacado && todosEmpacados) {
                EstadoDespacho estadoAnterior = despacho.getEstado();
                despacho.setEstado(EstadoDespacho.EN_VALIDACION);
                despachoRepository.save(despacho);
                historialDespachoRegistrador.registrar(despacho, estadoAnterior, usuario, "Todos los productos quedaron empacados");
            }

            return empacado
                    ? "Producto marcado como empacado"
                    : "Producto marcado como pendiente de empacar";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado marcando empacado el detalle {}", iddetalledespacho, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró actualizar el empaque. Por favor intente nuevamente");
        }
    }
}
