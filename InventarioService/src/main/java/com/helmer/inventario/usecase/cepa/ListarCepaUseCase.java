package com.helmer.inventario.usecase.cepa;

import com.helmer.inventario.domain.CepaDomain;

import java.util.List;
import java.util.UUID;

public interface ListarCepaUseCase {
    List<CepaDomain> execute(UUID idempresa);
}
