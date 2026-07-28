package com.helmer.inventario.usecase.cliente;

import com.helmer.inventario.domain.ClienteDomain;

import java.util.UUID;

public interface RegistrarClienteUseCase {
    String execute(ClienteDomain domain, UUID idempresa);
}
