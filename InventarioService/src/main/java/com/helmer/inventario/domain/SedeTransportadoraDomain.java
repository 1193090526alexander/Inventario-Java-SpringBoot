package com.helmer.inventario.domain;

import java.util.UUID;

public class SedeTransportadoraDomain {

    private final UUID idsedetransportadora;
    private final UUID idempresatransportadora;
    private final String nombresede;
    private final String direccion;
    private final MunicipioDomain municipio;
    private final String telefono;
    private final String personacontacto;
    private final boolean activa;

    private SedeTransportadoraDomain(Builder builder) {
        this.idsedetransportadora = builder.idsedetransportadora;
        this.idempresatransportadora = builder.idempresatransportadora;
        this.nombresede = builder.nombresede;
        this.direccion = builder.direccion;
        this.municipio = builder.municipio;
        this.telefono = builder.telefono;
        this.personacontacto = builder.personacontacto;
        this.activa = builder.activa;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdsedetransportadora() {
        return idsedetransportadora;
    }

    public UUID getIdempresatransportadora() {
        return idempresatransportadora;
    }

    public String getNombresede() {
        return nombresede;
    }

    public String getDireccion() {
        return direccion;
    }

    public MunicipioDomain getMunicipio() {
        return municipio;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getPersonacontacto() {
        return personacontacto;
    }

    public boolean isActiva() {
        return activa;
    }

    public static class Builder {
        private UUID idsedetransportadora;
        private UUID idempresatransportadora;
        private String nombresede;
        private String direccion;
        private MunicipioDomain municipio;
        private String telefono;
        private String personacontacto;
        private boolean activa = true;

        private Builder() {
        }

        public Builder idsedetransportadora(UUID v) {
            this.idsedetransportadora = v;
            return this;
        }

        public Builder idempresatransportadora(UUID v) {
            this.idempresatransportadora = v;
            return this;
        }

        public Builder nombresede(String v) {
            this.nombresede = v;
            return this;
        }

        public Builder direccion(String v) {
            this.direccion = v;
            return this;
        }

        public Builder municipio(MunicipioDomain v) {
            this.municipio = v;
            return this;
        }

        public Builder telefono(String v) {
            this.telefono = v;
            return this;
        }

        public Builder personacontacto(String v) {
            this.personacontacto = v;
            return this;
        }

        public Builder activa(boolean v) {
            this.activa = v;
            return this;
        }

        public SedeTransportadoraDomain build() {
            return new SedeTransportadoraDomain(this);
        }
    }
}
