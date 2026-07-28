package com.helmer.inventario.domain;

public class ConfiguracionEmpresaDomain {

    private final Integer litrosporlote;
    private final String nombreempresa;
    private final String logo;
    private final String color;
    private final String correo;
    private final String telefono;
    private final String direccion;
    private final String nit;
    private final String descripcion;

    public ConfiguracionEmpresaDomain(Integer litrosporlote, String nombreempresa, String logo, String color,
                                       String correo, String telefono, String direccion, String nit, String descripcion) {
        this.litrosporlote = litrosporlote;
        this.nombreempresa = nombreempresa;
        this.logo = logo;
        this.color = color;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.nit = nit;
        this.descripcion = descripcion;
    }

    public Integer getLitrosporlote() {
        return litrosporlote;
    }

    public String getNombreempresa() {
        return nombreempresa;
    }

    public String getLogo() {
        return logo;
    }

    public String getColor() {
        return color;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getNit() {
        return nit;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
