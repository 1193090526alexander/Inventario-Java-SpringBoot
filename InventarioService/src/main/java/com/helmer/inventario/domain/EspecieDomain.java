package com.helmer.inventario.domain;

import java.util.UUID;

/**
 * Se construye siempre mediante {@link Builder}: al registrar una especie nueva
 * idespecie llega nulo (la base de datos lo genera); al reconstruir desde la
 * base de datos ya viene poblado con lo que haya persistido.
 */
public class EspecieDomain {

    private final UUID idespecie;
    private final String nombre;

    private EspecieDomain(Builder builder) {
        this.idespecie = builder.idespecie;
        this.nombre = builder.nombre;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdespecie() {
        return idespecie;
    }

    public String getNombre() {
        return nombre;
    }

    public static class Builder {
        private UUID idespecie;
        private String nombre;

        private Builder() {
        }

        public Builder idespecie(UUID idespecie) {
            this.idespecie = idespecie;
            return this;
        }

        public Builder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public EspecieDomain build() {
            return new EspecieDomain(this);
        }
    }
}
