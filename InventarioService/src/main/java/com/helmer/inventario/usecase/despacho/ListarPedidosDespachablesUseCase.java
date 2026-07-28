package com.helmer.inventario.usecase.despacho;

import com.helmer.inventario.domain.PedidoDomain;

import java.util.List;
import java.util.UUID;

public interface ListarPedidosDespachablesUseCase {

    List<PedidoDomain> execute(UUID idempresa);
}
