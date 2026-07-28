package com.helmer.inventario.usecase.cliente;

import com.helmer.inventario.domain.ClienteDomain;

import java.util.List;
import java.util.UUID;

public interface ListarClienteUseCase {
    List<ClienteDomain> execute(UUID idempresa);
}
