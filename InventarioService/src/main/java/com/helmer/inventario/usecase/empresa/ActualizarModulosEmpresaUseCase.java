package com.helmer.inventario.usecase.empresa;

import java.util.List;
import java.util.UUID;

public interface ActualizarModulosEmpresaUseCase {
    String execute(UUID idempresa, List<String> modulos);
}
