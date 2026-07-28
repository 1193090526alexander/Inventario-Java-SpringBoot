package com.helmer.inventario.usecase.kardex;

import com.helmer.inventario.domain.KardexDomain;

import java.util.List;
import java.util.UUID;

public interface ListarKardexUseCase {

    List<KardexDomain> execute(UUID idempresa);
}
