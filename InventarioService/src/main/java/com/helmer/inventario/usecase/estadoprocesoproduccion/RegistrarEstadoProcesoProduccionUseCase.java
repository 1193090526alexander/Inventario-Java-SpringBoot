package com.helmer.inventario.usecase.estadoprocesoproduccion;

import com.helmer.inventario.domain.EstadoProcesoProduccionDomain;

import java.util.UUID;

public interface RegistrarEstadoProcesoProduccionUseCase {
    String execute(EstadoProcesoProduccionDomain domain, UUID idempresa);
}
