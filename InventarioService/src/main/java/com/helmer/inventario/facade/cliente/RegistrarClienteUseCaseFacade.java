package com.helmer.inventario.facade.cliente;

import com.helmer.inventario.ClienteDTO;

import java.util.UUID;

public interface RegistrarClienteUseCaseFacade {
    String execute(ClienteDTO dto, UUID idempresa);
}
