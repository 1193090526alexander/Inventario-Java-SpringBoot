package com.helmer.inventario.facade.cepa;

import com.helmer.inventario.CepaDTO;

import java.util.UUID;

public interface RegistrarCepaUseCaseFacade {
    String execute(CepaDTO dto, UUID idempresa);
}
