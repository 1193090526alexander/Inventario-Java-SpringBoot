package com.helmer.inventario.usecase.demanda;

import com.helmer.inventario.domain.DemandaCepaDomain;

import java.util.List;

public interface ConsultarDemandaUseCase {

    List<DemandaCepaDomain> execute();
}
