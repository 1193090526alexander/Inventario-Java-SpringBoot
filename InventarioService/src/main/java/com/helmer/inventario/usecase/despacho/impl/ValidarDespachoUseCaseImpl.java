package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.DetalleDespachoEntity;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.EstadoDetalleDespacho;
import com.helmer.inventario.domain.ValidarDespachoComando;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.HistorialDespachoRegistrador;
import com.helmer.inventario.usecase.despacho.ValidarDespachoUseCase;
import com.helmer.inventario.validator.despacho.DespachoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Paso 5: un segundo usuario, distinto del responsable, revisa cantidades,
 * lotes, producto/cepa. Si aprueba -> LISTO_PARA_ENVIAR y los detalles
 * quedan VALIDADO con su cantidad confirmada = la solicitada (ya se
 * verificó que cantidadpendiente llegó a 0 en el Paso 4). Si rechaza ->
 * vuelve a EN_PREPARACION con la observación del rechazo.
 */
@Service
public class ValidarDespachoUseCaseImpl implements ValidarDespachoUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ValidarDespachoUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final DespachoValidator despachoValidator;
    private final HistorialDespachoRegistrador historialDespachoRegistrador;

    public ValidarDespachoUseCaseImpl(
            DespachoRepository despachoRepository,
            DespachoValidator despachoValidator,
            HistorialDespachoRegistrador historialDespachoRegistrador) {
        this.despachoRepository = despachoRepository;
        this.despachoValidator = despachoValidator;
        this.historialDespachoRegistrador = historialDespachoRegistrador;
    }

    @Override
    @Transactional
    public String execute(ValidarDespachoComando comando) {
        try {
            DespachoEntity despacho = despachoRepository.findById(comando.getIdespacho())
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un despacho con id: " + comando.getIdespacho(),
                            "El despacho indicado no existe"
                    ));
            despachoValidator.validarEstadoActual(despacho, EstadoDespacho.EN_VALIDACION);
            despachoValidator.validarValidadorDistintoDelResponsable(despacho, comando.getIdvalidador());

            EstadoDespacho estadoAnterior = despacho.getEstado();
            despacho.setIdvalidador(comando.getIdvalidador());

            if (comando.isAprobado()) {
                int totalConfirmado = 0;
                for (DetalleDespachoEntity detalle : despacho.getDetalles()) {
                    detalle.setEstado(EstadoDetalleDespacho.VALIDADO);
                    detalle.setCantidadconfirmada(detalle.getCantidadsolicitada());
                }
                for (DetalleDespachoEntity detalle : despacho.getDetalles()) {
                    totalConfirmado += detalle.getCantidadconfirmada();
                }
                despacho.setCantidadtotalconfirmada(totalConfirmado);
                despacho.setEstado(EstadoDespacho.LISTO_PARA_ENVIAR);
            } else {
                for (DetalleDespachoEntity detalle : despacho.getDetalles()) {
                    detalle.setEstado(EstadoDetalleDespacho.EMPACANDO);
                }
                despacho.setEstado(EstadoDespacho.EN_PREPARACION);
                despacho.setObservaciones(comando.getObservaciones());
            }

            despachoRepository.save(despacho);
            historialDespachoRegistrador.registrar(despacho, estadoAnterior, comando.getIdvalidador(), comando.getObservaciones());

            return comando.isAprobado()
                    ? "Despacho " + despacho.getIdespacho() + " validado, listo para enviar"
                    : "Despacho " + despacho.getIdespacho() + " devuelto a preparación";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado validando el despacho {}", comando.getIdespacho(), exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró validar el despacho. Por favor intente nuevamente");
        }
    }
}
