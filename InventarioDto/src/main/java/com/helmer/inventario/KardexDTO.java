package com.helmer.inventario;

import java.util.Date;
import java.util.UUID;

public class KardexDTO {

    private UUID idkardex;
    private String lote;
    private String idop;
    private CepaDTO cepa;
    private UUID iddetalle;
    private String idpedido;
    private UUID idcliente;
    private Integer cantidad;
    private String tipoKardex;
    private Date fechavencimiento;
    private Date fechamaximadespacho;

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

    public String getIdop() {
        return idop;
    }

    public void setIdop(String idop) {
        this.idop = idop;
    }

    public CepaDTO getCepa() {
        return cepa;
    }

    public void setCepa(CepaDTO cepa) {
        this.cepa = cepa;
    }

    public UUID getIddetalle() {
        return iddetalle;
    }

    public void setIddetalle(UUID iddetalle) {
        this.iddetalle = iddetalle;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public void setIdpedido(String idpedido) {
        this.idpedido = idpedido;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getTipoKardex() {
        return tipoKardex;
    }

    public void setTipoKardex(String tipoKardex) {
        this.tipoKardex = tipoKardex;
    }

    public Date getFechavencimiento() {
        return fechavencimiento;
    }

    public void setFechavencimiento(Date fechavencimiento) {
        this.fechavencimiento = fechavencimiento;
    }

    public Date getFechamaximadespacho() {
        return fechamaximadespacho;
    }

    public void setFechamaximadespacho(Date fechamaximadespacho) {
        this.fechamaximadespacho = fechamaximadespacho;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final KardexDTO dto = new KardexDTO();

        private Builder() {
        }

        public Builder idkardex(UUID idkardex) {
            dto.setIdkardex(idkardex);
            return this;
        }

        public Builder lote(String lote) {
            dto.setLote(lote);
            return this;
        }

        public Builder idop(String idop) {
            dto.setIdop(idop);
            return this;
        }

        public Builder cepa(CepaDTO cepa) {
            dto.setCepa(cepa);
            return this;
        }

        public Builder iddetalle(UUID iddetalle) {
            dto.setIddetalle(iddetalle);
            return this;
        }

        public Builder idpedido(String idpedido) {
            dto.setIdpedido(idpedido);
            return this;
        }

        public Builder idcliente(UUID idcliente) {
            dto.setIdcliente(idcliente);
            return this;
        }

        public Builder cantidad(Integer cantidad) {
            dto.setCantidad(cantidad);
            return this;
        }

        public Builder tipoKardex(String tipoKardex) {
            dto.setTipoKardex(tipoKardex);
            return this;
        }

        public Builder fechavencimiento(Date fechavencimiento) {
            dto.setFechavencimiento(fechavencimiento);
            return this;
        }

        public Builder fechamaximadespacho(Date fechamaximadespacho) {
            dto.setFechamaximadespacho(fechamaximadespacho);
            return this;
        }

        public KardexDTO build() {
            return dto;
        }
    }
}
