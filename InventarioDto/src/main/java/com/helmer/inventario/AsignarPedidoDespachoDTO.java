package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

public class AsignarPedidoDespachoDTO {

    @NotBlank(message = "Debe seleccionar un pedido")
    private String idpedido;

    public String getIdpedido() {
        return idpedido;
    }

    public void setIdpedido(String idpedido) {
        this.idpedido = idpedido;
    }
}
