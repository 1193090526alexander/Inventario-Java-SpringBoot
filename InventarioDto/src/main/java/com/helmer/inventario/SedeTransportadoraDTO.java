package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class SedeTransportadoraDTO {

    private UUID idsedetransportadora;
    private UUID idempresatransportadora;

    @NotBlank(message = "El nombre de la sede es obligatorio")
    private String nombresede;

    @NotBlank(message = "La dirección es obligatoria")
    private String direccion;

    @NotNull(message = "Debe seleccionar un municipio para la sede")
    private MunicipioDTO municipio;

    private String telefono;
    private String personacontacto;
    private boolean activa;

    public UUID getIdsedetransportadora() {
        return idsedetransportadora;
    }

    public void setIdsedetransportadora(UUID idsedetransportadora) {
        this.idsedetransportadora = idsedetransportadora;
    }

    public UUID getIdempresatransportadora() {
        return idempresatransportadora;
    }

    public void setIdempresatransportadora(UUID idempresatransportadora) {
        this.idempresatransportadora = idempresatransportadora;
    }

    public String getNombresede() {
        return nombresede;
    }

    public void setNombresede(String nombresede) {
        this.nombresede = nombresede;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public MunicipioDTO getMunicipio() {
        return municipio;
    }

    public void setMunicipio(MunicipioDTO municipio) {
        this.municipio = municipio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getPersonacontacto() {
        return personacontacto;
    }

    public void setPersonacontacto(String personacontacto) {
        this.personacontacto = personacontacto;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final SedeTransportadoraDTO dto = new SedeTransportadoraDTO();

        private Builder() {
        }

        public Builder idsedetransportadora(UUID v) {
            dto.setIdsedetransportadora(v);
            return this;
        }

        public Builder idempresatransportadora(UUID v) {
            dto.setIdempresatransportadora(v);
            return this;
        }

        public Builder nombresede(String v) {
            dto.setNombresede(v);
            return this;
        }

        public Builder direccion(String v) {
            dto.setDireccion(v);
            return this;
        }

        public Builder municipio(MunicipioDTO v) {
            dto.setMunicipio(v);
            return this;
        }

        public Builder telefono(String v) {
            dto.setTelefono(v);
            return this;
        }

        public Builder personacontacto(String v) {
            dto.setPersonacontacto(v);
            return this;
        }

        public Builder activa(boolean v) {
            dto.setActiva(v);
            return this;
        }

        public SedeTransportadoraDTO build() {
            return dto;
        }
    }
}
