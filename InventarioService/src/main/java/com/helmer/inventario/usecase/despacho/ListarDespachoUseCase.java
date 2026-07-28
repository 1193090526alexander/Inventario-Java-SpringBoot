package com.helmer.inventario.usecase.despacho;

import com.helmer.inventario.domain.DespachoDomain;

import java.util.List;
import java.util.UUID;

public interface ListarDespachoUseCase {

    List<DespachoDomain> execute(UUID idempresa);
}
