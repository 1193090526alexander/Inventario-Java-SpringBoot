package com.helmer.inventario.domain;

import java.util.UUID;

public class EstadoPedidoDomain {

    private final UUID idestadopedido;
    private final String nombre;

    private EstadoPedidoDomain(Builder builder) {
        this.idestadopedido = builder.idestadopedido;
        this.nombre = builder.nombre;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdestadopedido() {
        return idestadopedido;
    }

    public String getNombre() {
        return nombre;
    }

    public static class Builder {
        private UUID idestadopedido;
        private String nombre;

        private Builder() {
        }

        public Builder idestadopedido(UUID idestadopedido) {
            this.idestadopedido = idestadopedido;
            return this;
        }

        public Builder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public EstadoPedidoDomain build() {
            return new EstadoPedidoDomain(this);
        }
    }
}
