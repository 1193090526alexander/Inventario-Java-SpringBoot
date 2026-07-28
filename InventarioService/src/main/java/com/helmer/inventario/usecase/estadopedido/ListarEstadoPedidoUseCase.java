package com.helmer.inventario.usecase.estadopedido;

import com.helmer.inventario.domain.EstadoPedidoDomain;

import java.util.List;
import java.util.UUID;

public interface ListarEstadoPedidoUseCase {

    List<EstadoPedidoDomain> execute(UUID idempresa);
}
