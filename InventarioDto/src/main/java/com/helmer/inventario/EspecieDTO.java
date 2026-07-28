package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class EspecieDTO {

    private UUID idespecie;

    @NotBlank(message = "El nombre de la especie es obligatorio")
    private String nombre;

    public UUID getIdespecie() {
        return idespecie;
    }

    public void setIdespecie(UUID idespecie) {
        this.idespecie = idespecie;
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
        private final EspecieDTO dto = new EspecieDTO();

        private Builder() {
        }

        public Builder idespecie(UUID idespecie) {
            dto.setIdespecie(idespecie);
            return this;
        }

        public Builder nombre(String nombre) {
            dto.setNombre(nombre);
            return this;
        }

        public EspecieDTO build() {
            return dto;
        }
    }
}
