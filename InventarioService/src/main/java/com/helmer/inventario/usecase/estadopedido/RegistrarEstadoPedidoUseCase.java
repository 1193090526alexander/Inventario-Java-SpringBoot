package com.helmer.inventario.usecase.estadopedido;

import com.helmer.inventario.domain.EstadoPedidoDomain;

import java.util.UUID;

public interface RegistrarEstadoPedidoUseCase {
    String execute(EstadoPedidoDomain domain, UUID idempresa);
}
