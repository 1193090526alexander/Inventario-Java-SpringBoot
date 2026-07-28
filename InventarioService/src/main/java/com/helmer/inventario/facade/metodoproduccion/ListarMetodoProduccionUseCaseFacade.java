package com.helmer.inventario.facade.metodoproduccion;

import com.helmer.inventario.MetodoProduccionDTO;

import java.util.List;
import java.util.UUID;

public interface ListarMetodoProduccionUseCaseFacade {
    List<MetodoProduccionDTO> execute(UUID idempresa);
}
