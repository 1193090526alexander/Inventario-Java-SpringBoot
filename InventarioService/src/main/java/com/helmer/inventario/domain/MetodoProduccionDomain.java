package com.helmer.inventario.domain;

public class MetodoProduccionDomain {

    private final String idmetodoproduccion;
    private final String nombre;

    private MetodoProduccionDomain(Builder builder) {
        this.idmetodoproduccion = builder.idmetodoproduccion;
        this.nombre = builder.nombre;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getIdmetodoproduccion() {
        return idmetodoproduccion;
    }

    public String getNombre() {
        return nombre;
    }

    public static class Builder {
        private String idmetodoproduccion;
        private String nombre;

        private Builder() {
        }

        public Builder idmetodoproduccion(String idmetodoproduccion) {
            this.idmetodoproduccion = idmetodoproduccion;
            return this;
        }

        public Builder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public MetodoProduccionDomain build() {
            return new MetodoProduccionDomain(this);
        }
    }
}
