package com.helmer.inventario.usecase.estadoprocesoproduccion;

import com.helmer.inventario.domain.EstadoProcesoProduccionDomain;

import java.util.List;
import java.util.UUID;

public interface ListarEstadoProcesoProduccionUseCase {

    List<EstadoProcesoProduccionDomain> execute(UUID idempresa);
}
