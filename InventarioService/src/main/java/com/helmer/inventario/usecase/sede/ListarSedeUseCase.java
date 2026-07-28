package com.helmer.inventario.usecase.sede;

import com.helmer.inventario.domain.SedeDomain;

import java.util.List;
import java.util.UUID;

public interface ListarSedeUseCase {

    List<SedeDomain> execute(UUID idcliente);
}
