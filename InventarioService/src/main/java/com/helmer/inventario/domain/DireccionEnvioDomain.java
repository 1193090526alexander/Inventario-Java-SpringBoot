package com.helmer.inventario.domain;

/**
 * Value Object: dirección de envío capturada directamente por el usuario al
 * crear el despacho (Paso 1) — no es una copia automática de una Sede,
 * porque en ese momento el despacho todavía no tiene pedido/cliente
 * asignado (eso pasa hasta el Paso 2). El frontend puede sugerir la
 * dirección de la sede del pedido una vez elegido, pero el dato que se
 * guarda es el que el usuario confirmó.
 */
public class DireccionEnvioDomain {

    private final String direccion;
    private final String municipio;
    private final String referencia;
    private final String nombreContacto;
    private final String telefonoContacto;

    public DireccionEnvioDomain(String direccion, String municipio, String referencia, String nombreContacto, String telefonoContacto) {
        this.direccion = direccion;
        this.municipio = municipio;
        this.referencia = referencia;
        this.nombreContacto = nombreContacto;
        this.telefonoContacto = telefonoContacto;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getMunicipio() {
        return municipio;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getNombreContacto() {
        return nombreContacto;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }
}
