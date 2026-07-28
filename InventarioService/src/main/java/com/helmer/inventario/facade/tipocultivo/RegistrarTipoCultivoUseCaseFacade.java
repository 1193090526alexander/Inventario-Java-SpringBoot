package com.helmer.inventario.facade.tipocultivo;

import com.helmer.inventario.TipoCultivoDTO;

import java.util.UUID;

public interface RegistrarTipoCultivoUseCaseFacade {
    void execute(TipoCultivoDTO dto, UUID idempresa);
}
