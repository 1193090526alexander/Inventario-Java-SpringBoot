package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.CancelarDespachoUseCase;
import com.helmer.inventario.usecase.despacho.HistorialDespachoRegistrador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Cancela un despacho antes de que salga físicamente (BORRADOR,
 * EN_PREPARACION o EN_VALIDACION). No hay Kardex que liberar: hasta este
 * punto el despacho nunca tocó el Kardex (eso solo pasa al confirmar en
 * AsignarTransporteUseCaseImpl) — el pedido simplemente queda libre para
 * que se le arme un despacho nuevo.
 */
@Service
public class CancelarDespachoUseCaseImpl implements CancelarDespachoUseCase {

    private static final List<EstadoDespacho> ESTADOS_CANCELABLES =
            List.of(EstadoDespacho.BORRADOR, EstadoDespacho.EN_PREPARACION, EstadoDespacho.EN_VALIDACION);

    private static final Logger LOGGER = LoggerFactory.getLogger(CancelarDespachoUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final HistorialDespachoRegistrador historialDespachoRegistrador;

    public CancelarDespachoUseCaseImpl(DespachoRepository despachoRepository, HistorialDespachoRegistrador historialDespachoRegistrador) {
        this.despachoRepository = despachoRepository;
        this.historialDespachoRegistrador = historialDespachoRegistrador;
    }

    @Override
    @Transactional
    public String execute(String idespacho, String usuario, String observaciones) {
        try {
            DespachoEntity despacho = despachoRepository.findById(idespacho)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un despacho con id: " + idespacho,
                            "El despacho indicado no existe"
                    ));
            if (!ESTADOS_CANCELABLES.contains(despacho.getEstado())) {
                throw ServiceCustomException.createBusinessException(
                        "El despacho " + idespacho + " está en estado " + despacho.getEstado() + ", ya no se puede cancelar",
                        "Un despacho ya despachado o entregado no se puede cancelar"
                );
            }

            EstadoDespacho estadoAnterior = despacho.getEstado();
            despacho.setEstado(EstadoDespacho.CANCELADO);
            despacho.setObservaciones(observaciones);
            despachoRepository.save(despacho);
            historialDespachoRegistrador.registrar(despacho, estadoAnterior, usuario, observaciones);

            return "Despacho " + idespacho + " cancelado";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado cancelando el despacho {}", idespacho, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró cancelar el despacho. Por favor intente nuevamente");
        }
    }
}
