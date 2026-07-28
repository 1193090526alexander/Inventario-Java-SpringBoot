package com.helmer.inventario.facade.especie;

import com.helmer.inventario.EspecieDTO;

import java.util.UUID;

public interface RegistrarEspecieUseCaseFacade {
    String execute(EspecieDTO dto, UUID idempresa);
}
