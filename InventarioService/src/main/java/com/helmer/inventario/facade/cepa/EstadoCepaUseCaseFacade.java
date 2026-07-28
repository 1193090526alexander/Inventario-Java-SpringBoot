package com.helmer.inventario.facade.cepa;

import com.helmer.inventario.EstadoCepaDTO;

import java.util.UUID;

public interface EstadoCepaUseCaseFacade {
    String execute(EstadoCepaDTO dto, UUID idempresa);
}
