package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class EstadoProcesoProduccionDTO {

    private UUID id;

    @NotBlank(message = "La convención es obligatoria")
    @Size(max = 10, message = "La convención debe tener máximo 10 caracteres")
    private String convencion;

    @NotBlank(message = "El significado es obligatorio")
    private String significado;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getConvencion() {
        return convencion;
    }

    public void setConvencion(String convencion) {
        this.convencion = convencion;
    }

    public String getSignificado() {
        return significado;
    }

    public void setSignificado(String significado) {
        this.significado = significado;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final EstadoProcesoProduccionDTO dto = new EstadoProcesoProduccionDTO();

        private Builder() {
        }

        public Builder id(UUID id) {
            dto.setId(id);
            return this;
        }

        public Builder convencion(String convencion) {
            dto.setConvencion(convencion);
            return this;
        }

        public Builder significado(String significado) {
            dto.setSignificado(significado);
            return this;
        }

        public EstadoProcesoProduccionDTO build() {
            return dto;
        }
    }
}
