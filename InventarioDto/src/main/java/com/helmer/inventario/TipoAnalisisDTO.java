package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class TipoAnalisisDTO {

    private UUID idtipoanalisis;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre debe tener máximo 150 caracteres")
    private String nombre;

    public UUID getIdtipoanalisis() {
        return idtipoanalisis;
    }

    public void setIdtipoanalisis(UUID idtipoanalisis) {
        this.idtipoanalisis = idtipoanalisis;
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
        private final TipoAnalisisDTO dto = new TipoAnalisisDTO();

        private Builder() {
        }

        public Builder idtipoanalisis(UUID idtipoanalisis) {
            dto.setIdtipoanalisis(idtipoanalisis);
            return this;
        }

        public Builder nombre(String nombre) {
            dto.setNombre(nombre);
            return this;
        }

        public TipoAnalisisDTO build() {
            return dto;
        }
    }
}
