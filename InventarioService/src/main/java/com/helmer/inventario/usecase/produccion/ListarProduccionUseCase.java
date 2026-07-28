package com.helmer.inventario.usecase.produccion;

import com.helmer.inventario.domain.ProduccionDomain;

import java.util.List;
import java.util.UUID;

public interface ListarProduccionUseCase {

    List<ProduccionDomain> execute(UUID idempresa);
}
