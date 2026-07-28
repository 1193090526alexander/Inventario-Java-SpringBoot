package com.helmer.inventario.domain;

import java.util.UUID;

public class TipoAnalisisDomain {

    private final UUID idtipoanalisis;
    private final String nombre;

    private TipoAnalisisDomain(Builder builder) {
        this.idtipoanalisis = builder.idtipoanalisis;
        this.nombre = builder.nombre;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdtipoanalisis() {
        return idtipoanalisis;
    }

    public String getNombre() {
        return nombre;
    }

    public static class Builder {
        private UUID idtipoanalisis;
        private String nombre;

        private Builder() {
        }

        public Builder idtipoanalisis(UUID idtipoanalisis) {
            this.idtipoanalisis = idtipoanalisis;
            return this;
        }

        public Builder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public TipoAnalisisDomain build() {
            return new TipoAnalisisDomain(this);
        }
    }
}
