package com.helmer.inventario.usecase.tipocultivo;

import com.helmer.inventario.domain.TipoCultivoDomain;

import java.util.List;
import java.util.UUID;

public interface ListarTipoCultivoUseCase {
    List<TipoCultivoDomain> execute(UUID idempresa);
}
