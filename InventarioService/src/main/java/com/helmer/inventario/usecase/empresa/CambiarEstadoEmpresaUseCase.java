package com.helmer.inventario.usecase.empresa;

import java.util.UUID;

public interface CambiarEstadoEmpresaUseCase {
    String execute(UUID idempresa, boolean activo);
}
