package com.helmer.inventario.domain;

import java.util.UUID;

public class DetallePedidoDomain {

    private final UUID iddetalle;
    private final CepaDomain cepa;
    private final Integer cantidad;
    private final EstadoPedidoDomain estadoDetallePedido;

    private DetallePedidoDomain(Builder builder) {
        this.iddetalle = builder.iddetalle;
        this.cepa = builder.cepa;
        this.cantidad = builder.cantidad;
        this.estadoDetallePedido = builder.estadoDetallePedido;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIddetalle() {
        return iddetalle;
    }

    public CepaDomain getCepa() {
        return cepa;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public EstadoPedidoDomain getEstadoDetallePedido() {
        return estadoDetallePedido;
    }

    public static class Builder {
        private UUID iddetalle;
        private CepaDomain cepa;
        private Integer cantidad;
        private EstadoPedidoDomain estadoDetallePedido;

        private Builder() {
        }

        public Builder iddetalle(UUID iddetalle) {
            this.iddetalle = iddetalle;
            return this;
        }

        public Builder cepa(CepaDomain cepa) {
            this.cepa = cepa;
            return this;
        }

        public Builder cantidad(Integer cantidad) {
            this.cantidad = cantidad;
            return this;
        }

        public Builder estadoDetallePedido(EstadoPedidoDomain estadoDetallePedido) {
            this.estadoDetallePedido = estadoDetallePedido;
            return this;
        }

        public DetallePedidoDomain build() {
            return new DetallePedidoDomain(this);
        }
    }
}
