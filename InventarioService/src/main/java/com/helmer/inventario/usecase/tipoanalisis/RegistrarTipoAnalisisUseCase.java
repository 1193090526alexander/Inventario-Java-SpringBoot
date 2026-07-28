package com.helmer.inventario.usecase.tipoanalisis;

import com.helmer.inventario.domain.TipoAnalisisDomain;

import java.util.UUID;

public interface RegistrarTipoAnalisisUseCase {

    String execute(TipoAnalisisDomain domain, UUID idempresa);
}
