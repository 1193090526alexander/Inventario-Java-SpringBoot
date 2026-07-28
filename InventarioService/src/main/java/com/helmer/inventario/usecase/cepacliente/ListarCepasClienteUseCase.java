package com.helmer.inventario.usecase.cepacliente;

import com.helmer.inventario.domain.CepaDomain;

import java.util.List;
import java.util.UUID;

public interface ListarCepasClienteUseCase {

    List<CepaDomain> execute(UUID idcliente);
}
