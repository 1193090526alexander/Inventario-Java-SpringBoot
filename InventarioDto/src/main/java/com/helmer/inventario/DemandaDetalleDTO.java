package com.helmer.inventario;

import java.util.UUID;

public class DemandaDetalleDTO {

    private UUID iddetalle;
    private String idpedido;
    private UUID idcliente;
    private Integer cantidad;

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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final DemandaDetalleDTO dto = new DemandaDetalleDTO();

        private Builder() {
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

        public DemandaDetalleDTO build() {
            return dto;
        }
    }
}
