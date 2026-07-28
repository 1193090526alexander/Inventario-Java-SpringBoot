package com.helmer.inventario.usecase.metodoproduccion;

import com.helmer.inventario.domain.MetodoProduccionDomain;

import java.util.List;
import java.util.UUID;

public interface ListarMetodoProduccionUseCase {
    List<MetodoProduccionDomain> execute(UUID idempresa);
}
