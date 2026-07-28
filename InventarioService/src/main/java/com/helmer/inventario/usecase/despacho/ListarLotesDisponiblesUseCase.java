package com.helmer.inventario.usecase.despacho;

import com.helmer.inventario.domain.DetalleDespachoLoteDomain;

import java.util.List;
import java.util.UUID;

public interface ListarLotesDisponiblesUseCase {

    /** Lotes de Kardex (RESERVADO) elegibles para repartir en el detalle
     * dado, con la cantidad restante después de descontar lo ya
     * comprometido en otros despachos — nunca lo que diga Kardex.cantidad a
     * secas. */
    List<DetalleDespachoLoteDomain> execute(UUID iddetalledespacho);
}
