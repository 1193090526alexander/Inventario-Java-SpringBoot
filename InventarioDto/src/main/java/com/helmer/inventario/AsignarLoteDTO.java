package com.helmer.inventario;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public class AsignarLoteDTO {

    @NotNull(message = "Debe indicar de qué detalle del despacho es esta asignación")
    private UUID iddetalledespacho;

    @NotNull(message = "Debe seleccionar el lote de Kardex")
    private UUID idkardex;

    @NotNull(message = "Debe indicar la cantidad a asignar")
    @Positive(message = "La cantidad debe ser mayor a cero")
    private Integer cantidadasignada;

    public UUID getIddetalledespacho() {
        return iddetalledespacho;
    }

    public void setIddetalledespacho(UUID iddetalledespacho) {
        this.iddetalledespacho = iddetalledespacho;
    }

    public UUID getIdkardex() {
        return idkardex;
    }

    public void setIdkardex(UUID idkardex) {
        this.idkardex = idkardex;
    }

    public Integer getCantidadasignada() {
        return cantidadasignada;
    }

    public void setCantidadasignada(Integer cantidadasignada) {
        this.cantidadasignada = cantidadasignada;
    }
}
