package com.helmer.inventario;

import  jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class PaisDTO {
    private UUID idpais;

    @NotBlank(message = "El nombre del país es obligatorio")
    private String nombre;

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public UUID getIdpais() {
        return idpais;
    }

    public void setIdpais(UUID idpais) {
        this.idpais = idpais;
    }
}
