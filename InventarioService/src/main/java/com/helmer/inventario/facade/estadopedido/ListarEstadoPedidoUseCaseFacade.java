package com.helmer.inventario.facade.estadopedido;

import com.helmer.inventario.EstadoPedidoDTO;

import java.util.List;
import java.util.UUID;

public interface ListarEstadoPedidoUseCaseFacade {

    List<EstadoPedidoDTO> execute(UUID idempresa);
}
