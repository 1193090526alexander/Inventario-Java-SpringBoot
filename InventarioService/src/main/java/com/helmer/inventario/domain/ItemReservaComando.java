package com.helmer.inventario.domain;

import java.util.UUID;

public class ItemReservaComando {

    private final UUID idkardex;
    private final UUID iddetalle;
    private final Integer cantidad;

    private ItemReservaComando(UUID idkardex, UUID iddetalle, Integer cantidad) {
        this.idkardex = idkardex;
        this.iddetalle = iddetalle;
        this.cantidad = cantidad;
    }

    public static ItemReservaComando de(UUID idkardex, UUID iddetalle, Integer cantidad) {
        return new ItemReservaComando(idkardex, iddetalle, cantidad);
    }

    public UUID getIdkardex() {
        return idkardex;
    }

    public UUID getIddetalle() {
        return iddetalle;
    }

    public Integer getCantidad() {
        return cantidad;
    }
}
