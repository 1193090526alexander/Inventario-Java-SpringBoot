package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

public class MetodoProduccionDTO {

    private String idmetodoproduccion;

    @NotBlank(message = "El nombre del método de producción es obligatorio")
    private String nombre;

    public String getIdmetodoproduccion() {
        return idmetodoproduccion;
    }

    public void setIdmetodoproduccion(String idmetodoproduccion) {
        this.idmetodoproduccion = idmetodoproduccion;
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
        private final MetodoProduccionDTO dto = new MetodoProduccionDTO();

        private Builder() {
        }

        public Builder idmetodoproduccion(String idmetodoproduccion) {
            dto.setIdmetodoproduccion(idmetodoproduccion);
            return this;
        }

        public Builder nombre(String nombre) {
            dto.setNombre(nombre);
            return this;
        }

        public MetodoProduccionDTO build() {
            return dto;
        }
    }
}
