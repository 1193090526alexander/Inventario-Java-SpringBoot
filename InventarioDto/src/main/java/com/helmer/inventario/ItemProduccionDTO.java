package com.helmer.inventario;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class ItemProduccionDTO {

    /** Nulo = cantidad "de relleno" sin pedido asociado. */
    private UUID iddetalle;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser un número mayor a cero")
    private Integer cantidad;

    public UUID getIddetalle() {
        return iddetalle;
    }

    public void setIddetalle(UUID iddetalle) {
        this.iddetalle = iddetalle;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
