package com.helmer.inventario.domain;

import java.util.List;

public class ReservarKardexComando {

    private final List<ItemReservaComando> items;

    private ReservarKardexComando(List<ItemReservaComando> items) {
        this.items = items;
    }

    public static ReservarKardexComando de(List<ItemReservaComando> items) {
        return new ReservarKardexComando(items);
    }

    public List<ItemReservaComando> getItems() {
        return items;
    }
}
