package com.helmer.inventario.facade.empresa;

import com.helmer.inventario.CambiarEstadoEmpresaDTO;

import java.util.UUID;

public interface CambiarEstadoEmpresaUseCaseFacade {
    String execute(UUID idempresa, CambiarEstadoEmpresaDTO dto);
}
