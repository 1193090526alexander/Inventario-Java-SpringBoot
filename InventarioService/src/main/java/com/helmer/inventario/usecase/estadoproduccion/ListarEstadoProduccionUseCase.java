package com.helmer.inventario.usecase.estadoproduccion;

import com.helmer.inventario.domain.EstadoProduccionDomain;

import java.util.List;
import java.util.UUID;

public interface ListarEstadoProduccionUseCase {

    List<EstadoProduccionDomain> execute(UUID idempresa);
}
