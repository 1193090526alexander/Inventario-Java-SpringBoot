package com.helmer.inventario.usecase.configuracionempresa;

import com.helmer.inventario.domain.ConfiguracionEmpresaDomain;

import java.util.UUID;

public interface ActualizarConfiguracionEmpresaUseCase {

    String execute(ConfiguracionEmpresaDomain domain, UUID idempresa);
}
