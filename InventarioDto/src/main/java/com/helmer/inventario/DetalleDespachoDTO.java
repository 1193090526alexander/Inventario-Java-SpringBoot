package com.helmer.inventario;

import java.util.List;
import java.util.UUID;

public class DetalleDespachoDTO {

    private UUID iddetalledespacho;
    private UUID iddetallepedido;
    private String idcepa;
    private String especie;
    private Integer cantidadsolicitada;
    private Integer cantidadpendiente;
    private Integer cantidadconfirmada;
    private String estado;
    private String observaciones;
    private List<DetalleDespachoLoteDTO> lotes;

    public UUID getIddetalledespacho() {
        return iddetalledespacho;
    }

    public void setIddetalledespacho(UUID iddetalledespacho) {
        this.iddetalledespacho = iddetalledespacho;
    }

    public UUID getIddetallepedido() {
        return iddetallepedido;
    }

    public void setIddetallepedido(UUID iddetallepedido) {
        this.iddetallepedido = iddetallepedido;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public void setIdcepa(String idcepa) {
        this.idcepa = idcepa;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public Integer getCantidadsolicitada() {
        return cantidadsolicitada;
    }

    public void setCantidadsolicitada(Integer cantidadsolicitada) {
        this.cantidadsolicitada = cantidadsolicitada;
    }

    public Integer getCantidadpendiente() {
        return cantidadpendiente;
    }

    public void setCantidadpendiente(Integer cantidadpendiente) {
        this.cantidadpendiente = cantidadpendiente;
    }

    public Integer getCantidadconfirmada() {
        return cantidadconfirmada;
    }

    public void setCantidadconfirmada(Integer cantidadconfirmada) {
        this.cantidadconfirmada = cantidadconfirmada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<DetalleDespachoLoteDTO> getLotes() {
        return lotes;
    }

    public void setLotes(List<DetalleDespachoLoteDTO> lotes) {
        this.lotes = lotes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final DetalleDespachoDTO dto = new DetalleDespachoDTO();

        private Builder() {
        }

        public Builder iddetalledespacho(UUID v) {
            dto.setIddetalledespacho(v);
            return this;
        }

        public Builder iddetallepedido(UUID v) {
            dto.setIddetallepedido(v);
            return this;
        }

        public Builder idcepa(String v) {
            dto.setIdcepa(v);
            return this;
        }

        public Builder especie(String v) {
            dto.setEspecie(v);
            return this;
        }

        public Builder cantidadsolicitada(Integer v) {
            dto.setCantidadsolicitada(v);
            return this;
        }

        public Builder cantidadpendiente(Integer v) {
            dto.setCantidadpendiente(v);
            return this;
        }

        public Builder cantidadconfirmada(Integer v) {
            dto.setCantidadconfirmada(v);
            return this;
        }

        public Builder estado(String v) {
            dto.setEstado(v);
            return this;
        }

        public Builder observaciones(String v) {
            dto.setObservaciones(v);
            return this;
        }

        public Builder lotes(List<DetalleDespachoLoteDTO> v) {
            dto.setLotes(v);
            return this;
        }

        public DetalleDespachoDTO build() {
            return dto;
        }
    }
}
