package com.helmer.inventario.usecase.empresa;

import java.util.List;
import java.util.UUID;

public interface MisModulosEmpresaUseCase {
    List<String> execute(UUID idempresa);
}
