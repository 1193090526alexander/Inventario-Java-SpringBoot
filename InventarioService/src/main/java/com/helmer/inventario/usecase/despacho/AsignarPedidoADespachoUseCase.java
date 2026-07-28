package com.helmer.inventario.usecase.despacho;

public interface AsignarPedidoADespachoUseCase {

    String execute(String idespacho, String idpedido, String usuario);
}
