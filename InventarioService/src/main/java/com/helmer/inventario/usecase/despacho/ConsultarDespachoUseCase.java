package com.helmer.inventario.usecase.despacho;

import com.helmer.inventario.domain.DespachoDomain;

public interface ConsultarDespachoUseCase {

    DespachoDomain execute(String idespacho);
}
