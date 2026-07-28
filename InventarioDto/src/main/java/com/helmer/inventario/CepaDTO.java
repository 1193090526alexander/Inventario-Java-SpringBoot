package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CepaDTO {

    private String idcepa;

    @NotNull(message = "Debe seleccionar una especie para la cepa")
    private EspecieDTO especie;

    @NotBlank(message = "El blanco biológico es obligatorio")
    private String blancobiologico;

    private boolean estado;

    public String getIdcepa() {
        return idcepa;
    }

    public void setIdcepa(String idcepa) {
        this.idcepa = idcepa;
    }

    public EspecieDTO getEspecie() {
        return especie;
    }

    public void setEspecie(EspecieDTO especie) {
        this.especie = especie;
    }

    public String getBlancobiologico() {
        return blancobiologico;
    }

    public void setBlancobiologico(String blancobiologico) {
        this.blancobiologico = blancobiologico;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final CepaDTO dto = new CepaDTO();

        private Builder() {
        }

        public Builder idcepa(String idcepa) {
            dto.setIdcepa(idcepa);
            return this;
        }

        public Builder especie(EspecieDTO especie) {
            dto.setEspecie(especie);
            return this;
        }

        public Builder blancobiologico(String blancobiologico) {
            dto.setBlancobiologico(blancobiologico);
            return this;
        }

        public Builder estado(boolean estado) {
            dto.setEstado(estado);
            return this;
        }

        public CepaDTO build() {
            return dto;
        }
    }
}
