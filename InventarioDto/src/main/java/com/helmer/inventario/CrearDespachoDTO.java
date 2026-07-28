package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

/**
 * La dirección de envío NO se pide aquí: en el Paso 1 el despacho todavía no
 * tiene pedido/cliente asociado, así que no hay de dónde tomarla. Se copia
 * automáticamente de la Sede del pedido en el Paso 2 (ver
 * AsignarPedidoADespachoUseCaseImpl).
 */
public class CrearDespachoDTO {

    @NotNull(message = "La fecha estimada de despacho es obligatoria")
    private Date fechaestimada;

    @NotBlank(message = "Debe indicar quién es el responsable del despacho")
    private String idresponsable;

    public Date getFechaestimada() {
        return fechaestimada;
    }

    public void setFechaestimada(Date fechaestimada) {
        this.fechaestimada = fechaestimada;
    }

    public String getIdresponsable() {
        return idresponsable;
    }

    public void setIdresponsable(String idresponsable) {
        this.idresponsable = idresponsable;
    }
}
