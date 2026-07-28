package com.helmer.inventario.facade.empresa;

import com.helmer.inventario.ActualizarModulosDTO;

import java.util.UUID;

public interface ActualizarModulosEmpresaUseCaseFacade {
    String execute(UUID idempresa, ActualizarModulosDTO dto);
}
