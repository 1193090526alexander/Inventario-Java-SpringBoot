package com.helmer.inventario.usecase.empresatransportadora;

import com.helmer.inventario.domain.SedeTransportadoraDomain;

import java.util.List;
import java.util.UUID;

public interface ListarSedeTransportadoraUseCase {

    List<SedeTransportadoraDomain> execute(UUID idempresatransportadora);
}
