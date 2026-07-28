package com.helmer.inventario.usecase.especie;

import com.helmer.inventario.domain.EspecieDomain;

import java.util.UUID;

public interface RegistrarEspecieUseCase {
    String execute(EspecieDomain domain, UUID idempresa);
}
