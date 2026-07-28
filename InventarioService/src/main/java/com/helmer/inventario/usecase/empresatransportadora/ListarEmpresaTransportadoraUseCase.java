package com.helmer.inventario.usecase.empresatransportadora;

import com.helmer.inventario.domain.EmpresaTransportadoraDomain;

import java.util.List;
import java.util.UUID;

public interface ListarEmpresaTransportadoraUseCase {

    List<EmpresaTransportadoraDomain> execute(UUID idempresa);
}
