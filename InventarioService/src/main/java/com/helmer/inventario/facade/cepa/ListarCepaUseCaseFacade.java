package com.helmer.inventario.facade.cepa;

import com.helmer.inventario.CepaDTO;

import java.util.List;
import java.util.UUID;

public interface ListarCepaUseCaseFacade {
    List<CepaDTO> execute(UUID idempresa);
}
