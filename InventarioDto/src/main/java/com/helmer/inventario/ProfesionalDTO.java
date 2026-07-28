package com.helmer.inventario;

import java.util.UUID;

public class ProfesionalDTO {

    private UUID id;
    private String nombreCompleto;
    private String correo;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ProfesionalDTO dto = new ProfesionalDTO();

        private Builder() {
        }

        public Builder id(UUID id) {
            dto.setId(id);
            return this;
        }

        public Builder nombreCompleto(String nombreCompleto) {
            dto.setNombreCompleto(nombreCompleto);
            return this;
        }

        public Builder correo(String correo) {
            dto.setCorreo(correo);
            return this;
        }

        public ProfesionalDTO build() {
            return dto;
        }
    }
}
