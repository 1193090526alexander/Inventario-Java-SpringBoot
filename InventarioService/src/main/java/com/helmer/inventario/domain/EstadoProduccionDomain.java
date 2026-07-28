package com.helmer.inventario.domain;

import java.util.UUID;

public class EstadoProduccionDomain {

    private final UUID idestadoproduccion;
    private final String nombre;

    private EstadoProduccionDomain(Builder builder) {
        this.idestadoproduccion = builder.idestadoproduccion;
        this.nombre = builder.nombre;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdestadoproduccion() {
        return idestadoproduccion;
    }

    public String getNombre() {
        return nombre;
    }

    public static class Builder {
        private UUID idestadoproduccion;
        private String nombre;

        private Builder() {
        }

        public Builder idestadoproduccion(UUID idestadoproduccion) {
            this.idestadoproduccion = idestadoproduccion;
            return this;
        }

        public Builder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public EstadoProduccionDomain build() {
            return new EstadoProduccionDomain(this);
        }
    }
}
