package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.PedidoRepository;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.HistorialDespachoRegistrador;
import com.helmer.inventario.usecase.despacho.RegistrarEntregaUseCase;
import com.helmer.inventario.validator.despacho.DespachoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Paso 7: el cliente recibió el pedido. */
@Service
public class RegistrarEntregaUseCaseImpl implements RegistrarEntregaUseCase {

    private static final String ESTADO_PEDIDO_ENTREGADO = "ENTREGADO";

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrarEntregaUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final PedidoRepository pedidoRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final DespachoValidator despachoValidator;
    private final HistorialDespachoRegistrador historialDespachoRegistrador;

    public RegistrarEntregaUseCaseImpl(
            DespachoRepository despachoRepository,
            PedidoRepository pedidoRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            DespachoValidator despachoValidator,
            HistorialDespachoRegistrador historialDespachoRegistrador) {
        this.despachoRepository = despachoRepository;
        this.pedidoRepository = pedidoRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.despachoValidator = despachoValidator;
        this.historialDespachoRegistrador = historialDespachoRegistrador;
    }

    @Override
    @Transactional
    public String execute(String idespacho, String usuario) {
        try {
            DespachoEntity despacho = despachoRepository.findById(idespacho)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un despacho con id: " + idespacho,
                            "El despacho indicado no existe"
                    ));
            despachoValidator.validarEstadoActual(despacho, EstadoDespacho.DESPACHADO);

            EstadoDespacho estadoAnterior = despacho.getEstado();
            despacho.setEstado(EstadoDespacho.ENTREGADO);
            despachoRepository.save(despacho);

            PedidoEntity pedido = despacho.getPedido();
            EstadoPedidoEntity estadoEntregado = estadoPedidoRepository.findByEmpresaIdempresaAndNombreIgnoreCase(
                            pedido.getEmpresa().getIdempresa(), ESTADO_PEDIDO_ENTREGADO)
                    .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                            "No existe el estado de pedido '" + ESTADO_PEDIDO_ENTREGADO + "'. Verifique la siembra de datos en estadopedido"
                    ));
            pedido.setEstadoPedido(estadoEntregado);
            pedidoRepository.save(pedido);

            historialDespachoRegistrador.registrar(despacho, estadoAnterior, usuario, "Entrega confirmada");

            return "Despacho " + idespacho + " marcado como entregado";
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado registrando la entrega del despacho {}", idespacho, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró registrar la entrega. Por favor intente nuevamente");
        }
    }
}
