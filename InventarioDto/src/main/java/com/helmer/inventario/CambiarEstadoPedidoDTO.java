package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

public class CambiarEstadoPedidoDTO {

    // Sin @NotBlank: siempre se sobrescribe con el {idpedido} de la URL
    // (ver EstadoPedidoController).
    private String idpedido;

    @NotBlank(message = "Debe indicar a qué estado desea mover el pedido")
    private String nombreEstado;

    public String getIdpedido() {
        return idpedido;
    }

    public void setIdpedido(String idpedido) {
        this.idpedido = idpedido;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }
}
