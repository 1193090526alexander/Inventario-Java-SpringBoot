package com.helmer.inventario.domain;

import java.util.UUID;

/**
 * iddetalle nulo = cantidad "de relleno" sin pedido asociado, para completar
 * el tamaño de lote de la producción.
 */
public class ItemProduccionComando {

    private final UUID iddetalle;
    private final Integer cantidad;

    private ItemProduccionComando(UUID iddetalle, Integer cantidad) {
        this.iddetalle = iddetalle;
        this.cantidad = cantidad;
    }

    public static ItemProduccionComando de(UUID iddetalle, Integer cantidad) {
        return new ItemProduccionComando(iddetalle, cantidad);
    }

    public UUID getIddetalle() {
        return iddetalle;
    }

    public Integer getCantidad() {
        return cantidad;
    }
}
