package com.helmer.inventario.facade.cliente;

import com.helmer.inventario.ClienteDTO;

import java.util.List;
import java.util.UUID;

public interface ListarClienteUseCaseFacade {
    List<ClienteDTO> execute(UUID idempresa);
}
