package com.helmer.inventario.facade.tipocultivo;

import com.helmer.inventario.TipoCultivoDTO;

import java.util.List;
import java.util.UUID;

public interface ListarTipoCultivoUseCaseFacade {
    List<TipoCultivoDTO> execute(UUID idempresa);
}
