package com.helmer.inventario.domain;

import java.util.Date;
import java.util.UUID;

public class CambioEstadoProduccionComando {

    private final String idop;
    private final String nombreEstado;
    private final Date fechavencimiento;
    private final UUID idestadoprocesoproduccion;
    private final String idmetodoproduccion;

    private CambioEstadoProduccionComando(
            String idop, String nombreEstado, Date fechavencimiento, UUID idestadoprocesoproduccion, String idmetodoproduccion) {
        this.idop = idop;
        this.nombreEstado = nombreEstado;
        this.fechavencimiento = fechavencimiento;
        this.idestadoprocesoproduccion = idestadoprocesoproduccion;
        this.idmetodoproduccion = idmetodoproduccion;
    }

    public static CambioEstadoProduccionComando de(
            String idop, String nombreEstado, Date fechavencimiento, UUID idestadoprocesoproduccion, String idmetodoproduccion) {
        return new CambioEstadoProduccionComando(idop, nombreEstado, fechavencimiento, idestadoprocesoproduccion, idmetodoproduccion);
    }

    public String getIdop() {
        return idop;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public Date getFechavencimiento() {
        return fechavencimiento;
    }

    public UUID getIdestadoprocesoproduccion() {
        return idestadoprocesoproduccion;
    }

    public String getIdmetodoproduccion() {
        return idmetodoproduccion;
    }
}
