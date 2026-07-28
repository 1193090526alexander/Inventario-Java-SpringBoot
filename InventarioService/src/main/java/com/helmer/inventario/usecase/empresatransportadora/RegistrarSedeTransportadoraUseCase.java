package com.helmer.inventario.usecase.empresatransportadora;

import com.helmer.inventario.domain.SedeTransportadoraDomain;

import java.util.UUID;

public interface RegistrarSedeTransportadoraUseCase {

    String execute(SedeTransportadoraDomain domain, UUID idempresa);
}
