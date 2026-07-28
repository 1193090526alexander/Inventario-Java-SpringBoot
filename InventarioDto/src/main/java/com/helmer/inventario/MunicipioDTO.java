package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class MunicipioDTO {
    private UUID idmunicipio;

    @NotBlank(message = "El nombre del municipio es obligatorio")
    private String nombre;

    @NotNull(message = "El departamento es obligatorio")
    private DepartamentoDTO departamento;

    public UUID getIdmunicipio() {
        return idmunicipio;
    }

    public void setIdmunicipio(UUID idmunicipio) {
        this.idmunicipio = idmunicipio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public DepartamentoDTO getDepartamento() {
        return departamento;
    }

    public void setDepartamento(DepartamentoDTO departamento) {
        this.departamento = departamento;
    }
}
