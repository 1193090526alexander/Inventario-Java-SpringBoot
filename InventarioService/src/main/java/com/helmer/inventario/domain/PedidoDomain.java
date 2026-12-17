package com.helmer.inventario.domain;

import com.helmer.inventario.service.ServiceCustomException;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Se construye siempre mediante {@link Builder}: al registrar un pedido nuevo
 * idpedido llega nulo (el caso de uso le asigna el consecutivo anual
 * P26-0001, P26-0002, ...), fechasolicitud siempre es "hoy" y estadoPedido
 * siempre nace en el estado inicial del flujo (ver RegistrarPedidoUseCase),
 * sin importar lo que envíe el cliente de la API. Al ser inmutable,
 * {@link #cambiarEstado(EstadoPedidoDomain)} no modifica la instancia actual:
 * devuelve una nueva con el estado cambiado.
 */
public class PedidoDomain {

    private final String idpedido;
    private final UUID idcliente;
    private final UUID idempleado;
    private final UUID idempresa;
    private final Date fechasolicitud;
    private final SedeDomain sede;
    private final Date fechaenvio;
    private final EstadoPedidoDomain estadoPedido;
    private final boolean pedidoanticipado;
    private final boolean enviosparciales;
    private final List<DetallePedidoDomain> detalles;

    private PedidoDomain(Builder builder) {
        this.idpedido = builder.idpedido;
        this.idcliente = builder.idcliente;
        this.idempleado = builder.idempleado;
        this.idempresa = builder.idempresa;
        this.fechasolicitud = builder.fechasolicitud;
        this.sede = builder.sede;
        this.fechaenvio = builder.fechaenvio;
        this.estadoPedido = builder.estadoPedido;
        this.pedidoanticipado = builder.pedidoanticipado;
        this.enviosparciales = builder.enviosparciales;
        this.detalles = builder.detalles == null ? List.of() : List.copyOf(builder.detalles);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getIdpedido() {
        return idpedido;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public UUID getIdempleado() {
        return idempleado;
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public Date getFechasolicitud() {
        return fechasolicitud;
    }

    public SedeDomain getSede() {
        return sede;
    }

    public Date getFechaenvio() {
        return fechaenvio;
    }

    public EstadoPedidoDomain getEstadoPedido() {
        return estadoPedido;
    }

    public boolean isPedidoanticipado() {
        return pedidoanticipado;
    }

    public boolean isEnviosparciales() {
        return enviosparciales;
    }

    public List<DetallePedidoDomain> getDetalles() {
        return detalles;
    }

    public PedidoDomain cambiarEstado(EstadoPedidoDomain nuevoEstado) {
        if (this.estadoPedido != null && this.estadoPedido.getNombre().equalsIgnoreCase(nuevoEstado.getNombre())) {
            throw ServiceCustomException.createBusinessException(
                    "El pedido " + idpedido + " ya se encuentra en estado " + nuevoEstado.getNombre(),
                    "El pedido ya se encuentra en estado " + nuevoEstado.getNombre()
            );
        }
        return builder()
                .idpedido(idpedido)
                .idcliente(idcliente)
                .idempleado(idempleado)
                .idempresa(idempresa)
                .fechasolicitud(fechasolicitud)
                .sede(sede)
                .fechaenvio(fechaenvio)
                .estadoPedido(nuevoEstado)
                .pedidoanticipado(pedidoanticipado)
                .enviosparciales(enviosparciales)
                .detalles(detalles)
                .build();
    }

    public static class Builder {
        private String idpedido;
        private UUID idcliente;
        private UUID idempleado;
        private UUID idempresa;
        private Date fechasolicitud;
        private SedeDomain sede;
        private Date fechaenvio;
        private EstadoPedidoDomain estadoPedido;
        private boolean pedidoanticipado;
        private boolean enviosparciales;
        private List<DetallePedidoDomain> detalles;

        private Builder() {
        }

        public Builder idpedido(String idpedido) {
            this.idpedido = idpedido;
            return this;
        }

        public Builder idcliente(UUID idcliente) {
            this.idcliente = idcliente;
            return this;
        }

        public Builder idempleado(UUID idempleado) {
            this.idempleado = idempleado;
            return this;
        }

        public Builder idempresa(UUID idempresa) {
            this.idempresa = idempresa;
            return this;
        }

        public Builder fechasolicitud(Date fechasolicitud) {
            this.fechasolicitud = fechasolicitud;
            return this;
        }

        public Builder sede(SedeDomain sede) {
            this.sede = sede;
            return this;
        }

        public Builder fechaenvio(Date fechaenvio) {
            this.fechaenvio = fechaenvio;
            return this;
        }

        public Builder estadoPedido(EstadoPedidoDomain estadoPedido) {
            this.estadoPedido = estadoPedido;
            return this;
        }

        public Builder pedidoanticipado(boolean pedidoanticipado) {
            this.pedidoanticipado = pedidoanticipado;
            return this;
        }

        public Builder enviosparciales(boolean enviosparciales) {
            this.enviosparciales = enviosparciales;
            return this;
        }

        public Builder detalles(List<DetallePedidoDomain> detalles) {
            this.detalles = detalles;
            return this;
        }

        public PedidoDomain build() {
            return new PedidoDomain(this);
        }
    }
}
