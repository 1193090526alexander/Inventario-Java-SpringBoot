package com.helmer.inventario;

import java.util.UUID;

public class DetalleDespachoLoteDTO {

    private UUID iddetalledespacholote;
    private UUID idkardex;
    private String lote;
    private String idcepa;
    private Integer cantidadasignada;

    public UUID getIddetalledespacholote() {
        return iddetalledespacholote;
    }

    public void setIddetalledespacholote(UUID iddetalledespacholote) {
        this.iddetalledespacholote = iddetalledespacholote;
    }

    public UUID getIdkardex() {
        return idkardex;
    }

    public void setIdkardex(UUID idkardex) {
        this.idkardex = idkardex;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public void setIdcepa(String idcepa) {
        this.idcepa = idcepa;
    }

    public Integer getCantidadasignada() {
        return cantidadasignada;
    }

    public void setCantidadasignada(Integer cantidadasignada) {
        this.cantidadasignada = cantidadasignada;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final DetalleDespachoLoteDTO dto = new DetalleDespachoLoteDTO();

        private Builder() {
        }

        public Builder iddetalledespacholote(UUID v) {
            dto.setIddetalledespacholote(v);
            return this;
        }

        public Builder idkardex(UUID v) {
            dto.setIdkardex(v);
            return this;
        }

        public Builder lote(String v) {
            dto.setLote(v);
            return this;
        }

        public Builder idcepa(String v) {
            dto.setIdcepa(v);
            return this;
        }

        public Builder cantidadasignada(Integer v) {
            dto.setCantidadasignada(v);
            return this;
        }

        public DetalleDespachoLoteDTO build() {
            return dto;
        }
    }
}
