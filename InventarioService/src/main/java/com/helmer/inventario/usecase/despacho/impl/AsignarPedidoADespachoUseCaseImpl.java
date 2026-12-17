package com.helmer.inventario.usecase.despacho.impl;

import com.helmer.inventario.DespachoEntity;
import com.helmer.inventario.DespachoRepository;
import com.helmer.inventario.DetalleDespachoEntity;
import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.DetallePedidoRepository;
import com.helmer.inventario.DireccionEnvioEmbeddable;
import com.helmer.inventario.EstadoDespacho;
import com.helmer.inventario.EstadoDetalleDespacho;
import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.PedidoRepository;
import com.helmer.inventario.SedeEntity;
import com.helmer.inventario.service.ServiceCustomException;
import com.helmer.inventario.usecase.despacho.AsignarPedidoADespachoUseCase;
import com.helmer.inventario.usecase.despacho.HistorialDespachoRegistrador;
import com.helmer.inventario.usecase.pedido.impl.RecalculadorEstadoPedido;
import com.helmer.inventario.validator.despacho.DespachoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Paso 2: agregar el pedido al despacho. Solo pedidos 100% disponibles en
 * Kardex, sin otro despacho activo (ver DespachoValidator). Copia cada línea
 * de DetallePedido a un DetalleDespacho nuevo, pasa el despacho a
 * EN_PREPARACION y cada línea del pedido a EN_DESPACHO.
 */
@Service
public class AsignarPedidoADespachoUseCaseImpl implements AsignarPedidoADespachoUseCase {

    private static final String ESTADO_DETALLE_EN_DESPACHO = "EN_DESPACHO";

    private static final Logger LOGGER = LoggerFactory.getLogger(AsignarPedidoADespachoUseCaseImpl.class);

    private final DespachoRepository despachoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final EstadoPedidoRepository estadoPedidoRepository;
    private final DespachoValidator despachoValidator;
    private final HistorialDespachoRegistrador historialDespachoRegistrador;
    private final RecalculadorEstadoPedido recalculadorEstadoPedido;

    public AsignarPedidoADespachoUseCaseImpl(
            DespachoRepository despachoRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            EstadoPedidoRepository estadoPedidoRepository,
            DespachoValidator despachoValidator,
            HistorialDespachoRegistrador historialDespachoRegistrador,
            RecalculadorEstadoPedido recalculadorEstadoPedido) {
        this.despachoRepository = despachoRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.despachoValidator = despachoValidator;
        this.historialDespachoRegistrador = historialDespachoRegistrador;
        this.recalculadorEstadoPedido = recalculadorEstadoPedido;
    }

    @Override
    @Transactional
    public String execute(String idespacho, String idpedido, String usuario) {
        try {
            DespachoEntity despacho = despachoRepository.findById(idespacho)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un despacho con id: " + idespacho,
                            "El despacho indicado no existe"
                    ));
            despachoValidator.validarEstadoActual(despacho, EstadoDespacho.BORRADOR);

            PedidoEntity pedido = pedidoRepository.findById(idpedido)
                    .orElseThrow(() -> ServiceCustomException.createBusinessException(
                            "No existe un pedido con id: " + idpedido,
                            "El pedido indicado no existe"
                    ));
            if (!pedido.getEmpresa().getIdempresa().equals(despacho.getEmpresa().getIdempresa())) {
                throw ServiceCustomException.createBusinessException(
                        "El pedido " + idpedido + " no pertenece a la empresa del despacho " + idespacho,
                        "El pedido indicado no existe"
                );
            }
            despachoValidator.validarPedidoParaAsignar(pedido);

            EstadoDespacho estadoAnterior = despacho.getEstado();
            despacho.setPedido(pedido);
            despacho.setDireccionEnvio(direccionDesdeSede(pedido.getSede()));

            // Importante: se agrega a la colección YA administrada por Hibernate
            // (despacho.getDetalles(), inicializada vacía desde que se creó el
            // despacho) en vez de reemplazarla con un ArrayList nuevo — hacer
            // despacho.setDetalles(nuevaLista) rompe el cascade de inserción
            // porque Hibernate deja de reconocer la colección como la misma
            // que ya está trackeando para este OneToMany(mappedBy=...).
            int totalPendiente = 0;
            for (DetallePedidoEntity detallePedido : pedido.getDetalles()) {
                DetalleDespachoEntity detalle = new DetalleDespachoEntity();
                detalle.setDespacho(despacho);
                detalle.setDetallePedido(detallePedido);
                detalle.setCantidadsolicitada(detallePedido.getCantidad());
                detalle.setCantidadpendiente(detallePedido.getCantidad());
                detalle.setCantidadconfirmada(0);
                detalle.setEstado(EstadoDetalleDespacho.PENDIENTE);
                detalle.setEmpresa(despacho.getEmpresa());
                despacho.getDetalles().add(detalle);
                totalPendiente += detallePedido.getCantidad();
            }
            despacho.setCantidadtotalpendiente(totalPendiente);
            despacho.setCantidadtotalconfirmada(0);
            despacho.setEstado(EstadoDespacho.EN_PREPARACION);

            despachoRepository.save(despacho);
            marcarLineasEnDespacho(pedido);
            historialDespachoRegistrador.registrar(despacho, estadoAnterior, usuario, "Pedido " + idpedido + " agregado al despacho");

            return "Pedido " + idpedido + " agregado al despacho " + idespacho;
        } catch (ServiceCustomException exception) {
            throw exception;
        } catch (Exception exception) {
            LOGGER.error("Error inesperado asignando pedido {} al despacho {}", idpedido, idespacho, exception);
            throw ServiceCustomException.createTechnicalException(exception, "No se logró agregar el pedido al despacho. Por favor intente nuevamente");
        }
    }

    private void marcarLineasEnDespacho(PedidoEntity pedido) {
        EstadoPedidoEntity estadoEnDespacho = estadoPedidoRepository
                .findByEmpresaIdempresaAndNombreIgnoreCase(pedido.getEmpresa().getIdempresa(), ESTADO_DETALLE_EN_DESPACHO)
                .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                        "No existe el estado de pedido '" + ESTADO_DETALLE_EN_DESPACHO + "'. Verifique la siembra de datos en estadopedido"
                ));
        for (DetallePedidoEntity detalle : pedido.getDetalles()) {
            detalle.setEstadoDetallePedido(estadoEnDespacho);
            detallePedidoRepository.save(detalle);
        }
        recalculadorEstadoPedido.recalcular(pedido);
    }

    /** La dirección de envío del despacho se toma de la sede del pedido — no
     * se captura a mano en el Paso 1, donde el despacho todavía no tiene
     * pedido asociado. */
    private DireccionEnvioEmbeddable direccionDesdeSede(SedeEntity sede) {
        return new DireccionEnvioEmbeddable(
                sede.getDireccion(),
                sede.getMunicipio() != null ? sede.getMunicipio().getNombre() : null,
                sede.getReferenciaespecifica(),
                sede.getNombrecontacto(),
                sede.getTelefonocontacto()
        );
    }
}
