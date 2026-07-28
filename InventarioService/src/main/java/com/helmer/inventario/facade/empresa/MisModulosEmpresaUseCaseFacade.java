package com.helmer.inventario.facade.empresa;

import java.util.List;
import java.util.UUID;

public interface MisModulosEmpresaUseCaseFacade {
    List<String> execute(UUID idempresa);
}
