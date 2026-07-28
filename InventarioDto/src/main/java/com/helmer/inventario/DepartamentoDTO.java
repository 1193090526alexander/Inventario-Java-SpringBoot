package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class DepartamentoDTO {
    private UUID iddepartamento;

    @NotBlank(message = "El nombre del departamento es obligatorio")
    private String nombre;

    @NotNull(message = "Debe seleccionar un país para el departamento")
    private PaisDTO pais;

    public UUID getIddepartamento() {
        return iddepartamento;
    }

    public void setIddepartamento(UUID iddepartamento) {
        this.iddepartamento = iddepartamento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public PaisDTO getPais() {
        return pais;
    }

    public void setPais(PaisDTO pais) {
        this.pais = pais;
    }
}
