package com.helmer.inventario.facade.pedido;

import com.helmer.inventario.FiltroPedidoDTO;
import com.helmer.inventario.PedidoDTO;

import java.util.List;

public interface ListarPedidoUseCaseFacade {

    List<PedidoDTO> execute(FiltroPedidoDTO filtro);
}
