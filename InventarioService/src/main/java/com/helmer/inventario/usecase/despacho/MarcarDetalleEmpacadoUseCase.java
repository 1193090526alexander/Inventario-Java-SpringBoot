package com.helmer.inventario.usecase.despacho;

import java.util.UUID;

public interface MarcarDetalleEmpacadoUseCase {

    String execute(UUID iddetalledespacho, boolean empacado, String usuario);
}
