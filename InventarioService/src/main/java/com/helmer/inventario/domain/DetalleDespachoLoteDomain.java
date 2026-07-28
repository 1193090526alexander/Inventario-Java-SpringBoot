package com.helmer.inventario.domain;

import java.util.UUID;

public class DetalleDespachoLoteDomain {

    private final UUID iddetalledespacholote;
    private final UUID idkardex;
    private final String lote;
    private final String idcepa;
    private final Integer cantidadasignada;

    private DetalleDespachoLoteDomain(Builder builder) {
        this.iddetalledespacholote = builder.iddetalledespacholote;
        this.idkardex = builder.idkardex;
        this.lote = builder.lote;
        this.idcepa = builder.idcepa;
        this.cantidadasignada = builder.cantidadasignada;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIddetalledespacholote() {
        return iddetalledespacholote;
    }

    public UUID getIdkardex() {
        return idkardex;
    }

    public String getLote() {
        return lote;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public Integer getCantidadasignada() {
        return cantidadasignada;
    }

    public static class Builder {
        private UUID iddetalledespacholote;
        private UUID idkardex;
        private String lote;
        private String idcepa;
        private Integer cantidadasignada;

        private Builder() {
        }

        public Builder iddetalledespacholote(UUID v) {
            this.iddetalledespacholote = v;
            return this;
        }

        public Builder idkardex(UUID v) {
            this.idkardex = v;
            return this;
        }

        public Builder lote(String v) {
            this.lote = v;
            return this;
        }

        public Builder idcepa(String v) {
            this.idcepa = v;
            return this;
        }

        public Builder cantidadasignada(Integer v) {
            this.cantidadasignada = v;
            return this;
        }

        public DetalleDespachoLoteDomain build() {
            return new DetalleDespachoLoteDomain(this);
        }
    }
}
