package com.helmer.inventario.domain;

import java.util.UUID;

/**
 * Todos los campos son opcionales (null = "sin filtrar por esto"). Si
 * idcliente viene nulo, se listan los pedidos de TODOS los clientes — eso
 * solo lo puede pedir ADMIN/USUARIO; para CLIENTE, el controller siempre
 * fuerza idcliente al de su propio token antes de llegar aquí.
 */
public class FiltroPedidoDomain {

    private final UUID idcliente;
    private final String idpedido;
    private final String idcepa;
    private final UUID idespecie;
    private final UUID idempresa;

    private FiltroPedidoDomain(Builder builder) {
        this.idcliente = builder.idcliente;
        this.idpedido = builder.idpedido;
        this.idcepa = builder.idcepa;
        this.idespecie = builder.idespecie;
        this.idempresa = builder.idempresa;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public UUID getIdespecie() {
        return idespecie;
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public static class Builder {
        private UUID idcliente;
        private String idpedido;
        private String idcepa;
        private UUID idespecie;
        private UUID idempresa;

        private Builder() {
        }

        public Builder idcliente(UUID idcliente) {
            this.idcliente = idcliente;
            return this;
        }

        public Builder idpedido(String idpedido) {
            this.idpedido = idpedido;
            return this;
        }

        public Builder idcepa(String idcepa) {
            this.idcepa = idcepa;
            return this;
        }

        public Builder idespecie(UUID idespecie) {
            this.idespecie = idespecie;
            return this;
        }

        public Builder idempresa(UUID idempresa) {
            this.idempresa = idempresa;
            return this;
        }

        public FiltroPedidoDomain build() {
            return new FiltroPedidoDomain(this);
        }
    }
}
