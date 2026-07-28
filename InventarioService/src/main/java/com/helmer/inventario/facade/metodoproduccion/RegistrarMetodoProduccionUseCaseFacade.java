package com.helmer.inventario.facade.metodoproduccion;

import com.helmer.inventario.MetodoProduccionDTO;

import java.util.UUID;

public interface RegistrarMetodoProduccionUseCaseFacade {
    String execute(MetodoProduccionDTO dto, UUID idempresa);
}
