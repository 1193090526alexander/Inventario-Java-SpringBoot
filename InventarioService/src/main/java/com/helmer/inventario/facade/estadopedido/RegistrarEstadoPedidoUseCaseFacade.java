package com.helmer.inventario.facade.estadopedido;

import com.helmer.inventario.EstadoPedidoDTO;

import java.util.UUID;

public interface RegistrarEstadoPedidoUseCaseFacade {
    String execute(EstadoPedidoDTO dto, UUID idempresa);
}
