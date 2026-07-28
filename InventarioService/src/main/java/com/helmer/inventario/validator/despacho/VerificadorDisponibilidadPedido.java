package com.helmer.inventario.validator.despacho;

import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.KardexRepository;
import com.helmer.inventario.PedidoEntity;
import com.helmer.inventario.TipoKardex;
import org.springframework.stereotype.Component;

/**
 * Domain service (regla de negocio que no pertenece a un único agregado: no
 * es de Pedido ni de Kardex, es la relación entre los dos). Un pedido está
 * "100% disponible" cuando CADA línea de detalle tiene, sumado, tanto Kardex
 * RESERVADO como cantidad pidió — si falta una sola unidad de una sola
 * línea, el pedido completo no es despachable (no se permiten despachos
 * parciales todavía, ver §12 del diseño).
 */
@Component
public class VerificadorDisponibilidadPedido {

    private final KardexRepository kardexRepository;

    public VerificadorDisponibilidadPedido(KardexRepository kardexRepository) {
        this.kardexRepository = kardexRepository;
    }

    public boolean esDespachable(PedidoEntity pedido) {
        if (pedido.getDetalles() == null || pedido.getDetalles().isEmpty()) {
            return false;
        }
        for (DetallePedidoEntity detalle : pedido.getDetalles()) {
            Integer reservado = kardexRepository.sumCantidadByDetalleIddetalleAndTipoKardex(detalle.getIddetalle(), TipoKardex.RESERVADO);
            if (reservado == null || reservado < detalle.getCantidad()) {
                return false;
            }
        }
        return true;
    }
}
