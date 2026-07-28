package com.helmer.inventario.domain;

import java.util.UUID;

public class EstadoProcesoProduccionDomain {

    private final UUID id;
    private final String convencion;
    private final String significado;

    private EstadoProcesoProduccionDomain(Builder builder) {
        this.id = builder.id;
        this.convencion = builder.convencion;
        this.significado = builder.significado;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getConvencion() {
        return convencion;
    }

    public String getSignificado() {
        return significado;
    }

    public static class Builder {
        private UUID id;
        private String convencion;
        private String significado;

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder convencion(String convencion) {
            this.convencion = convencion;
            return this;
        }

        public Builder significado(String significado) {
            this.significado = significado;
            return this;
        }

        public EstadoProcesoProduccionDomain build() {
            return new EstadoProcesoProduccionDomain(this);
        }
    }
}
