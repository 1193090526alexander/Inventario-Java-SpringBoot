package com.helmer.inventario.usecase.cepa;

import com.helmer.inventario.domain.CepaDomain;

import java.util.UUID;

public interface RegistrarCepaUseCase {
    String execute(CepaDomain domain, UUID idempresa);
}
