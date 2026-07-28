package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class EstadoProduccionDTO {

    private UUID idestadoproduccion;

    @NotBlank(message = "El nombre del estado es obligatorio")
    private String nombre;

    public UUID getIdestadoproduccion() {
        return idestadoproduccion;
    }

    public void setIdestadoproduccion(UUID idestadoproduccion) {
        this.idestadoproduccion = idestadoproduccion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final EstadoProduccionDTO dto = new EstadoProduccionDTO();

        private Builder() {
        }

        public Builder idestadoproduccion(UUID idestadoproduccion) {
            dto.setIdestadoproduccion(idestadoproduccion);
            return this;
        }

        public Builder nombre(String nombre) {
            dto.setNombre(nombre);
            return this;
        }

        public EstadoProduccionDTO build() {
            return dto;
        }
    }
}
