package com.helmer.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class    ReservarKardexDTO {

    @NotEmpty(message = "Debe indicar al menos un lote a reservar")
    @Valid
    private List<ItemReservaDTO> items;

    public List<ItemReservaDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemReservaDTO> items) {
        this.items = items;
    }
}
