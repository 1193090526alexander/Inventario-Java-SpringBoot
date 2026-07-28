package com.helmer.inventario.usecase.especie;

import com.helmer.inventario.domain.EspecieDomain;

import java.util.List;
import java.util.UUID;

public interface ListarEspecieUseCase {
    List<EspecieDomain> execute(UUID idempresa);
}
