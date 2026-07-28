package com.helmer.inventario.facade.especie;

import com.helmer.inventario.EspecieDTO;

import java.util.List;
import java.util.UUID;

public interface ListarEspecieUseCaseFacade {
    List<EspecieDTO> execute(UUID idempresa);
}
