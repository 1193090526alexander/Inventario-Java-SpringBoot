package com.helmer.inventario.usecase.metodoproduccion;

import com.helmer.inventario.domain.MetodoProduccionDomain;

import java.util.UUID;

public interface RegistrarMetodoProduccionUseCase {
    String execute(MetodoProduccionDomain domain, UUID idempresa);
}
