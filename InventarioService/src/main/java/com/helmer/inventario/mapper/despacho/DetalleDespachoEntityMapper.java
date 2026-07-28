package com.helmer.inventario.mapper.despacho;

import com.helmer.inventario.DetalleDespachoEntity;
import com.helmer.inventario.DetalleDespachoLoteEntity;
import com.helmer.inventario.domain.DetalleDespachoDomain;
import com.helmer.inventario.domain.DetalleDespachoLoteDomain;
import org.springframework.stereotype.Component;

@Component
public class DetalleDespachoEntityMapper {

    public DetalleDespachoDomain toDomain(DetalleDespachoEntity entity) {
        if (entity == null) {
            return null;
        }
        return DetalleDespachoDomain.builder()
                .iddetalledespacho(entity.getIddetalledespacho())
                .iddetallepedido(entity.getDetallePedido().getIddetalle())
                .idcepa(entity.getDetallePedido().getIdcepa())
                .especie(entity.getDetallePedido().getCepa() != null && entity.getDetallePedido().getCepa().getEspecie() != null
                        ? entity.getDetallePedido().getCepa().getEspecie().getNombre()
                        : null)
                .cantidadsolicitada(entity.getCantidadsolicitada())
                .cantidadpendiente(entity.getCantidadpendiente())
                .cantidadconfirmada(entity.getCantidadconfirmada())
                .estado(entity.getEstado().name())
                .observaciones(entity.getObservaciones())
                .lotes(entity.getLotes().stream().map(this::toDomainLote).toList())
                .build();
    }

    private DetalleDespachoLoteDomain toDomainLote(DetalleDespachoLoteEntity entity) {
        return DetalleDespachoLoteDomain.builder()
                .iddetalledespacholote(entity.getIddetalledespacholote())
                .idkardex(entity.getKardex().getIdkardex())
                .lote(entity.getKardex().getLote())
                .idcepa(entity.getKardex().getProduccion().getIdcepa())
                .cantidadasignada(entity.getCantidadasignada())
                .build();
    }
}
