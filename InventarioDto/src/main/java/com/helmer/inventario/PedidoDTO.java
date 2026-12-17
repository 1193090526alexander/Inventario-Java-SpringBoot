package com.helmer.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public class PedidoDTO {

    private String idpedido;

    // Sin @NotNull: un CLIENTE no lo envía, el controller lo completa con el
    // idcliente de su token antes de que el caso de uso lo valide (ver
    // RegistrarPedidoController y ContextoUsuarioActual.idclienteEfectivo).
    // También queda nulo a propósito en un pedido sin cliente (reserva
    // interna con idempleado en su lugar).
    private UUID idcliente;

    // Id de Keycloak del empleado a cargo, cuando el pedido no tiene cliente
    // (reserva interna). Exactamente uno de idcliente/idempleado debe venir
    // lleno — lo valida PedidoValidator, no una anotación acá.
    private UUID idempleado;

    // Nunca lo envía el llamador: el controller siempre lo sobrescribe con
    // ContextoUsuarioActual.idempresaEfectiva() antes de validar/registrar,
    // igual que hace con idcliente — así no se puede spoofear la empresa.
    private UUID idempresa;

    private Date fechasolicitud;

    // Sin @NotNull: obligatoria solo para pedidos de cliente; un pedido sin
    // cliente (reserva interna) no lleva sede. Lo exige PedidoValidator.
    private SedeDTO sede;

    @NotNull(message = "La fecha de envío es obligatoria")
    private Date fechaenvio;

    private EstadoPedidoDTO estadoPedido;
    private boolean pedidoanticipado;
    private boolean enviosparciales;

    @NotEmpty(message = "Debe indicar al menos una cepa para el pedido")
    @Valid
    private List<DetallePedidoDTO> detalles;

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

    public UUID getIdempleado() {
        return idempleado;
    }

    public void setIdempleado(UUID idempleado) {
        this.idempleado = idempleado;
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public void setIdempresa(UUID idempresa) {
        this.idempresa = idempresa;
    }

    public Date getFechasolicitud() {
        return fechasolicitud;
    }

    public void setFechasolicitud(Date fechasolicitud) {
        this.fechasolicitud = fechasolicitud;
    }

    public SedeDTO getSede() {
        return sede;
    }

    public void setSede(SedeDTO sede) {
        this.sede = sede;
    }

    public Date getFechaenvio() {
        return fechaenvio;
    }

    public void setFechaenvio(Date fechaenvio) {
        this.fechaenvio = fechaenvio;
    }

    public EstadoPedidoDTO getEstadoPedido() {
        return estadoPedido;
    }

    public void setEstadoPedido(EstadoPedidoDTO estadoPedido) {
        this.estadoPedido = estadoPedido;
    }

    public boolean isPedidoanticipado() {
        return pedidoanticipado;
    }

    public void setPedidoanticipado(boolean pedidoanticipado) {
        this.pedidoanticipado = pedidoanticipado;
    }

    public boolean isEnviosparciales() {
        return enviosparciales;
    }

    public void setEnviosparciales(boolean enviosparciales) {
        this.enviosparciales = enviosparciales;
    }

    public List<DetallePedidoDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetallePedidoDTO> detalles) {
        this.detalles = detalles;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final PedidoDTO dto = new PedidoDTO();

        private Builder() {
        }

        public Builder idpedido(String idpedido) {
            dto.setIdpedido(idpedido);
            return this;
        }

        public Builder idcliente(UUID idcliente) {
            dto.setIdcliente(idcliente);
            return this;
        }

        public Builder idempleado(UUID idempleado) {
            dto.setIdempleado(idempleado);
            return this;
        }

        public Builder idempresa(UUID idempresa) {
            dto.setIdempresa(idempresa);
            return this;
        }

        public Builder fechasolicitud(Date fechasolicitud) {
            dto.setFechasolicitud(fechasolicitud);
            return this;
        }

        public Builder sede(SedeDTO sede) {
            dto.setSede(sede);
            return this;
        }

        public Builder fechaenvio(Date fechaenvio) {
            dto.setFechaenvio(fechaenvio);
            return this;
        }

        public Builder estadoPedido(EstadoPedidoDTO estadoPedido) {
            dto.setEstadoPedido(estadoPedido);
            return this;
        }

        public Builder pedidoanticipado(boolean pedidoanticipado) {
            dto.setPedidoanticipado(pedidoanticipado);
            return this;
        }

        public Builder enviosparciales(boolean enviosparciales) {
            dto.setEnviosparciales(enviosparciales);
            return this;
        }

        public Builder detalles(List<DetallePedidoDTO> detalles) {
            dto.setDetalles(detalles);
            return this;
        }

        public PedidoDTO build() {
            return dto;
        }
    }
}
