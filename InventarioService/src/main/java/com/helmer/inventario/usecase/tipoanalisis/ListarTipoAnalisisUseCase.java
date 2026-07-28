package com.helmer.inventario.usecase.tipoanalisis;

import com.helmer.inventario.domain.TipoAnalisisDomain;

import java.util.List;
import java.util.UUID;

public interface ListarTipoAnalisisUseCase {

    List<TipoAnalisisDomain> execute(UUID idempresa);
}
