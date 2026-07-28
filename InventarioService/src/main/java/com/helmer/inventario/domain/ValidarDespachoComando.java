package com.helmer.inventario.domain;

public class ValidarDespachoComando {

    private final String idespacho;
    private final String idvalidador;
    private final boolean aprobado;
    private final String observaciones;

    private ValidarDespachoComando(String idespacho, String idvalidador, boolean aprobado, String observaciones) {
        this.idespacho = idespacho;
        this.idvalidador = idvalidador;
        this.aprobado = aprobado;
        this.observaciones = observaciones;
    }

    public static ValidarDespachoComando de(String idespacho, String idvalidador, boolean aprobado, String observaciones) {
        return new ValidarDespachoComando(idespacho, idvalidador, aprobado, observaciones);
    }

    public String getIdespacho() {
        return idespacho;
    }

    public String getIdvalidador() {
        return idvalidador;
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public String getObservaciones() {
        return observaciones;
    }
}
