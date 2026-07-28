package com.helmer.inventario.domain;

public class CambioEstadoPedidoComando {

    private final String idpedido;
    private final String nombreEstado;

    private CambioEstadoPedidoComando(String idpedido, String nombreEstado) {
        this.idpedido = idpedido;
        this.nombreEstado = nombreEstado;
    }

    public static CambioEstadoPedidoComando de(String idpedido, String nombreEstado) {
        return new CambioEstadoPedidoComando(idpedido, nombreEstado);
    }

    public String getIdpedido() {
        return idpedido;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }
}
