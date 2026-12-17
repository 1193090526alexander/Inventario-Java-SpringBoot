package com.helmer.inventario.usecase.pedido.impl;

import com.helmer.inventario.EstadoPedidoEntity;
import com.helmer.inventario.EstadoPedidoRepository;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.PedidoRepository;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * El estado del pedido ya no se asigna a mano en el flujo de
 * producción/calidad/despacho: se calcula a partir del estado de sus
 * líneas (DetallePedido.estadoDetallePedido). Si todas coinciden en la
 * misma etapa, el pedido muestra esa etapa; si están repartidas en etapas
 * distintas, se usa EN_PROCESO para indicar "en proceso, líneas en
 * distintas etapas" en vez de forzar una sola etapa incorrecta.
 */
@Component
public class RecalculadorEstadoPedido {

    private static final String ESTADO_CANCELADO = "CANCELADO";
    private static final String ESTADO_MIXTO = "EN_PROCESO";

    private final EstadoPedidoRepository estadoPedidoRepository;
    private final PedidoRepository pedidoRepository;

    public RecalculadorEstadoPedido(EstadoPedidoRepository estadoPedidoRepository, PedidoRepository pedidoRepository) {
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    public void recalcular(PedidoEntity pedido) {
        if (pedido == null || ESTADO_CANCELADO.equalsIgnoreCase(pedido.getEstadoPedido().getNombre())) {
            return; // CANCELADO es terminal: no se recalcula por encima de una cancelación.
        }

        Set<String> nombresDeLasLineas = pedido.getDetalles().stream()
                .map(detalle -> detalle.getEstadoDetallePedido().getNombre())
                .collect(Collectors.toSet());

        String nombreObjetivo = nombresDeLasLineas.size() == 1 ? nombresDeLasLineas.iterator().next() : ESTADO_MIXTO;

        if (nombreObjetivo.equalsIgnoreCase(pedido.getEstadoPedido().getNombre())) {
            return;
        }

        EstadoPedidoEntity estadoObjetivo = estadoPedidoRepository
                .findByEmpresaIdempresaAndNombreIgnoreCase(pedido.getEmpresa().getIdempresa(), nombreObjetivo)
                .orElseThrow(() -> ServiceCustomException.createTechnicalException(
                        "No existe el estado de pedido '" + nombreObjetivo + "'. Verifique la siembra de datos en estadopedido"
                ));

        pedido.setEstadoPedido(estadoObjetivo);
        pedidoRepository.save(pedido);
    }
}
