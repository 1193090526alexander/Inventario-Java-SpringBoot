package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

import java.util.Date;
import java.util.UUID;

public class CambioEstadoProduccionDTO {

    // Sin @NotBlank: siempre se sobrescribe con el {idop} de la URL
    // (ver AvanzarEstadoProduccionController).
    private String idop;

    @NotBlank(message = "Debe indicar a qué estado desea mover la producción")
    private String nombreEstado;

    /** Solo se usa (y se exige) al pasar a TERMINADA: la fecha de vencimiento del lote producido. */
    private Date fechavencimiento;

    /** Solo se usa (y se exige) al pasar a EN_PROCESO: la fase de proceso con la que arranca. */
    private UUID idestadoprocesoproduccion;

    /** Solo se usa (y se exige) al pasar a EN_PROCESO: el método de producción con el que arranca. */
    private String idmetodoproduccion;

    public String getIdop() {
        return idop;
    }

    public void setIdop(String idop) {
        this.idop = idop;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }

    public Date getFechavencimiento() {
        return fechavencimiento;
    }

    public void setFechavencimiento(Date fechavencimiento) {
        this.fechavencimiento = fechavencimiento;
    }

    public UUID getIdestadoprocesoproduccion() {
        return idestadoprocesoproduccion;
    }

    public void setIdestadoprocesoproduccion(UUID idestadoprocesoproduccion) {
        this.idestadoprocesoproduccion = idestadoprocesoproduccion;
    }

    public String getIdmetodoproduccion() {
        return idmetodoproduccion;
    }

    public void setIdmetodoproduccion(String idmetodoproduccion) {
        this.idmetodoproduccion = idmetodoproduccion;
    }
}
