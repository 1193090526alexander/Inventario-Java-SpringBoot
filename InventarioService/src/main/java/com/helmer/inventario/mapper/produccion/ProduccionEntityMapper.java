package com.helmer.inventario.mapper.produccion;

import com.helmer.inventario.DetallePedidoEntity;
import com.helmer.inventario.ProduccionDetalleEntity;
import com.helmer.inventario.ProduccionEntity;
import com.helmer.inventario.domain.DemandaDetalleDomain;
import com.helmer.inventario.domain.ProduccionDomain;
import com.helmer.inventario.mapper.calidad.CalidadEntityMapper;
import com.helmer.inventario.mapper.cepa.CepaEntityMapper;
import com.helmer.inventario.mapper.estadoprocesoproduccion.EstadoProcesoProduccionEntityMapper;
import com.helmer.inventario.mapper.estadoproduccion.EstadoProduccionEntityMapper;
import com.helmer.inventario.mapper.metodoproduccion.MetodoProduccionEntityMapper;
import org.springframework.stereotype.Component;

@Component
public class ProduccionEntityMapper {

    private final CepaEntityMapper cepaEntityMapper;
    private final EstadoProduccionEntityMapper estadoProduccionEntityMapper;
    private final MetodoProduccionEntityMapper metodoProduccionEntityMapper;
    private final EstadoProcesoProduccionEntityMapper estadoProcesoProduccionEntityMapper;
    private final CalidadEntityMapper calidadEntityMapper;

    public ProduccionEntityMapper(
            CepaEntityMapper cepaEntityMapper,
            EstadoProduccionEntityMapper estadoProduccionEntityMapper,
            MetodoProduccionEntityMapper metodoProduccionEntityMapper,
            EstadoProcesoProduccionEntityMapper estadoProcesoProduccionEntityMapper,
            CalidadEntityMapper calidadEntityMapper) {
        this.cepaEntityMapper = cepaEntityMapper;
        this.estadoProduccionEntityMapper = estadoProduccionEntityMapper;
        this.metodoProduccionEntityMapper = metodoProduccionEntityMapper;
        this.estadoProcesoProduccionEntityMapper = estadoProcesoProduccionEntityMapper;
        this.calidadEntityMapper = calidadEntityMapper;
    }

    public ProduccionDomain toDomain(ProduccionEntity entity) {
        if (entity == null) {
            return null;
        }

        return ProduccionDomain.builder()
                .idop(entity.getIdop())
                .lote(entity.getLote())
                .cepa(cepaEntityMapper.toDomain(entity.getCepa()))
                .idpedido(entity.getPedido() != null ? entity.getPedido().getIdpedido() : null)
                .idcliente(entity.getCliente() != null ? entity.getCliente().getIdcliente() : null)
                .estadoProduccion(estadoProduccionEntityMapper.toDomain(entity.getEstadoProduccion()))
                .idprofesional(entity.getIdprofesional())
                .fechainicioproceso(entity.getFechainicioproceso())
                .fechafinproceso(entity.getFechafinproceso())
                .metodoProduccion(metodoProduccionEntityMapper.toDomain(entity.getMetodoProduccion()))
                .estadoProcesoProduccion(estadoProcesoProduccionEntityMapper.toDomain(entity.getEstadoProcesoProduccion()))
                .enviadoACalidad(entity.isEnviadoacalidad())
                .fechaEnvioCalidad(entity.getFechaenviocalidad())
                .fechavencimiento(entity.getFechavencimiento())
                .detalles(entity.getDetalles().stream().map(this::toDetalleDomain).toList())
                .calidades(entity.getCalidades().stream().map(calidadEntityMapper::toDomain).toList())
                .build();
    }

    private DemandaDetalleDomain toDetalleDomain(ProduccionDetalleEntity produccionDetalle) {
        DetallePedidoEntity detalle = produccionDetalle.getDetalle();
        return new DemandaDetalleDomain(
                detalle != null ? detalle.getIddetalle() : null,
                detalle != null ? detalle.getPedido().getIdpedido() : null,
                detalle != null ? detalle.getPedido().getCliente().getIdcliente() : null,
                produccionDetalle.getCantidad()
        );
    }
}
