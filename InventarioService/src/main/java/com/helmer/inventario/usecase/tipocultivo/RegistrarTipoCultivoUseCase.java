package com.helmer.inventario.usecase.tipocultivo;

import com.helmer.inventario.domain.TipoCultivoDomain;

import java.util.UUID;

public interface RegistrarTipoCultivoUseCase {
    void execute(TipoCultivoDomain domain, UUID idempresa);
}
