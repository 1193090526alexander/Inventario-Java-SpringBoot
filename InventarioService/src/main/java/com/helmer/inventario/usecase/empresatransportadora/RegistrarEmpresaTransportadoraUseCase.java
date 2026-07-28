package com.helmer.inventario.usecase.empresatransportadora;

import com.helmer.inventario.domain.EmpresaTransportadoraDomain;

import java.util.UUID;

public interface RegistrarEmpresaTransportadoraUseCase {

    String execute(EmpresaTransportadoraDomain domain, UUID idempresa);
}
