package com.helmer.inventario.usecase.pedido;

import com.helmer.inventario.domain.FiltroPedidoDomain;
import com.helmer.inventario.domain.PedidoDomain;

import java.util.List;

public interface ListarPedidoUseCase {

    List<PedidoDomain> execute(FiltroPedidoDomain filtro);
}
