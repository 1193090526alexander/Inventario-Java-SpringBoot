package com.helmer.inventario.domain;

import java.util.List;
import java.util.UUID;

public class DetalleDespachoDomain {

    private final UUID iddetalledespacho;
    private final UUID iddetallepedido;
    private final String idcepa;
    private final String especie;
    private final Integer cantidadsolicitada;
    private final Integer cantidadpendiente;
    private final Integer cantidadconfirmada;
    private final String estado;
    private final String observaciones;
    private final List<DetalleDespachoLoteDomain> lotes;

    private DetalleDespachoDomain(Builder builder) {
        this.iddetalledespacho = builder.iddetalledespacho;
        this.iddetallepedido = builder.iddetallepedido;
        this.idcepa = builder.idcepa;
        this.especie = builder.especie;
        this.cantidadsolicitada = builder.cantidadsolicitada;
        this.cantidadpendiente = builder.cantidadpendiente;
        this.cantidadconfirmada = builder.cantidadconfirmada;
        this.estado = builder.estado;
        this.observaciones = builder.observaciones;
        this.lotes = builder.lotes == null ? List.of() : List.copyOf(builder.lotes);
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIddetalledespacho() {
        return iddetalledespacho;
    }

    public UUID getIddetallepedido() {
        return iddetallepedido;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public String getEspecie() {
        return especie;
    }

    public Integer getCantidadsolicitada() {
        return cantidadsolicitada;
    }

    public Integer getCantidadpendiente() {
        return cantidadpendiente;
    }

    public Integer getCantidadconfirmada() {
        return cantidadconfirmada;
    }

    public String getEstado() {
        return estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public List<DetalleDespachoLoteDomain> getLotes() {
        return lotes;
    }

    public static class Builder {
        private UUID iddetalledespacho;
        private UUID iddetallepedido;
        private String idcepa;
        private String especie;
        private Integer cantidadsolicitada;
        private Integer cantidadpendiente;
        private Integer cantidadconfirmada;
        private String estado;
        private String observaciones;
        private List<DetalleDespachoLoteDomain> lotes;

        private Builder() {
        }

        public Builder iddetalledespacho(UUID v) {
            this.iddetalledespacho = v;
            return this;
        }

        public Builder iddetallepedido(UUID v) {
            this.iddetallepedido = v;
            return this;
        }

        public Builder idcepa(String v) {
            this.idcepa = v;
            return this;
        }

        public Builder especie(String v) {
            this.especie = v;
            return this;
        }

        public Builder cantidadsolicitada(Integer v) {
            this.cantidadsolicitada = v;
            return this;
        }

        public Builder cantidadpendiente(Integer v) {
            this.cantidadpendiente = v;
            return this;
        }

        public Builder cantidadconfirmada(Integer v) {
            this.cantidadconfirmada = v;
            return this;
        }

        public Builder estado(String v) {
            this.estado = v;
            return this;
        }

        public Builder observaciones(String v) {
            this.observaciones = v;
            return this;
        }

        public Builder lotes(List<DetalleDespachoLoteDomain> v) {
            this.lotes = v;
            return this;
        }

        public DetalleDespachoDomain build() {
            return new DetalleDespachoDomain(this);
        }
    }
}
