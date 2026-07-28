package com.helmer.inventario.facade.estadoproduccion;

import com.helmer.inventario.EstadoProduccionDTO;

import java.util.List;
import java.util.UUID;

public interface ListarEstadoProduccionUseCaseFacade {

    List<EstadoProduccionDTO> execute(UUID idempresa);
}
