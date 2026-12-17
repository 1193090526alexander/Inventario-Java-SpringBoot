package com.helmer.inventario;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class DetallePedidoDTO {

    private UUID iddetalle;

    @NotNull(message = "Debe seleccionar una cepa válida en cada línea del pedido")
    private CepaDTO cepa;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser un número mayor a cero")
    private Integer cantidad;

    private EstadoPedidoDTO estadoDetallePedido;

    public UUID getIddetalle() {
        return iddetalle;
    }

    public void setIddetalle(UUID iddetalle) {
        this.iddetalle = iddetalle;
    }

    public CepaDTO getCepa() {
        return cepa;
    }

    public void setCepa(CepaDTO cepa) {
        this.cepa = cepa;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public EstadoPedidoDTO getEstadoDetallePedido() {
        return estadoDetallePedido;
    }

    public void setEstadoDetallePedido(EstadoPedidoDTO estadoDetallePedido) {
        this.estadoDetallePedido = estadoDetallePedido;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final DetallePedidoDTO dto = new DetallePedidoDTO();

        private Builder() {
        }

        public Builder iddetalle(UUID iddetalle) {
            dto.setIddetalle(iddetalle);
            return this;
        }

        public Builder cepa(CepaDTO cepa) {
            dto.setCepa(cepa);
            return this;
        }

        public Builder cantidad(Integer cantidad) {
            dto.setCantidad(cantidad);
            return this;
        }

        public Builder estadoDetallePedido(EstadoPedidoDTO estadoDetallePedido) {
            dto.setEstadoDetallePedido(estadoDetallePedido);
            return this;
        }

        public DetallePedidoDTO build() {
            return dto;
        }
    }
}
