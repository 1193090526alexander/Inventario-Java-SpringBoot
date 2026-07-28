package com.helmer.inventario.mapper.kardex;

import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.KardexEntity;
import com.helmer.inventario.domain.KardexDomain;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import org.springframework.stereotype.Component;

/**
 * Solo {@code toDomain}: un Kardex nunca lo arma un usuario a mano desde un
 * DTO de entrada, siempre nace como resultado de una producción terminada o
 * de una reserva (ver RegistrarProduccionUseCaseImpl / ReservarDemandaUseCaseImpl).
 * idpedido/idcliente se derivan de {@code detalle.pedido}, nunca se guardan
 * directamente en la fila.
 */
@Component
public class KardexEntityMapper {

    private final CepaEntityMapper cepaEntityMapper;

    public KardexEntityMapper(CepaEntityMapper cepaEntityMapper) {
        this.cepaEntityMapper = cepaEntityMapper;
    }

    public KardexDomain toDomain(KardexEntity entity) {
        if (entity == null) {
            return null;
        }

        DetallePedidoEntity detalle = entity.getDetalle();

        return KardexDomain.builder()
                .idkardex(entity.getIdkardex())
                .lote(entity.getLote())
                .idop(entity.getProduccion().getIdop())
                .cepa(cepaEntityMapper.toDomain(entity.getProduccion().getCepa()))
                .iddetalle(detalle != null ? detalle.getIddetalle() : null)
                .idpedido(detalle != null ? detalle.getPedido().getIdpedido() : null)
                .idcliente(detalle != null ? detalle.getPedido().getCliente().getIdcliente() : null)
                .cantidad(entity.getCantidad())
                .tipoKardex(entity.getTipoKardex())
                .fechavencimiento(entity.getFechavencimiento())
                .fechamaximadespacho(entity.getFechamaximadespacho())
                .build();
    }
}
