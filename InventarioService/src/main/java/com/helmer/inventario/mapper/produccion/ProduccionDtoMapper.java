package com.helmer.inventario.mapper.produccion;

import com.helmer.inventario.DemandaDetalleDTO;
import com.helmer.inventario.ProduccionDTO;
import com.helmer.inventario.domain.DemandaDetalleDomain;
import com.helmer.inventario.domain.ProduccionDomain;
import com.helmer.inventario.mapper.calidad.CalidadDtoMapper;
import com.helmer.inventario.mapper.cepa.CepaDtoMapper;
import com.helmer.inventario.mapper.estadoprocesoproduccion.EstadoProcesoProduccionDtoMapper;
import com.helmer.inventario.mapper.estadoproduccion.EstadoProduccionDtoMapper;
import com.helmer.inventario.mapper.metodoproduccion.MetodoProduccionDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class ProduccionDtoMapper {

    private final CepaDtoMapper cepaDtoMapper;
    private final EstadoProduccionDtoMapper estadoProduccionDtoMapper;
    private final MetodoProduccionDtoMapper metodoProduccionDtoMapper;
    private final EstadoProcesoProduccionDtoMapper estadoProcesoProduccionDtoMapper;
    private final CalidadDtoMapper calidadDtoMapper;

    public ProduccionDtoMapper(
            CepaDtoMapper cepaDtoMapper,
            EstadoProduccionDtoMapper estadoProduccionDtoMapper,
            MetodoProduccionDtoMapper metodoProduccionDtoMapper,
            EstadoProcesoProduccionDtoMapper estadoProcesoProduccionDtoMapper,
            CalidadDtoMapper calidadDtoMapper) {
        this.cepaDtoMapper = cepaDtoMapper;
        this.estadoProduccionDtoMapper = estadoProduccionDtoMapper;
        this.metodoProduccionDtoMapper = metodoProduccionDtoMapper;
        this.estadoProcesoProduccionDtoMapper = estadoProcesoProduccionDtoMapper;
        this.calidadDtoMapper = calidadDtoMapper;
    }

    public ProduccionDTO toDto(ProduccionDomain domain) {
        if (domain == null) {
            return null;
        }

        return ProduccionDTO.builder()
                .idop(domain.getIdop())
                .lote(domain.getLote())
                .cepa(cepaDtoMapper.toDto(domain.getCepa()))
                .idpedido(domain.getIdpedido())
                .idcliente(domain.getIdcliente())
                .estadoProduccion(estadoProduccionDtoMapper.toDto(domain.getEstadoProduccion()))
                .idprofesional(domain.getIdprofesional())
                .fechainicioproceso(domain.getFechainicioproceso())
                .fechafinproceso(domain.getFechafinproceso())
                .metodoProduccion(metodoProduccionDtoMapper.toDto(domain.getMetodoProduccion()))
                .estadoProcesoProduccion(estadoProcesoProduccionDtoMapper.toDto(domain.getEstadoProcesoProduccion()))
                .enviadoACalidad(domain.isEnviadoACalidad())
                .fechaEnvioCalidad(domain.getFechaEnvioCalidad())
                .fechavencimiento(domain.getFechavencimiento())
                .detalles(domain.getDetalles().stream().map(this::toDetalleDto).toList())
                .calidades(domain.getCalidades().stream().map(calidadDtoMapper::toDto).toList())
                .build();
    }

    private DemandaDetalleDTO toDetalleDto(DemandaDetalleDomain domain) {
        return DemandaDetalleDTO.builder()
                .iddetalle(domain.getIddetalle())
                .idpedido(domain.getIdpedido())
                .idcliente(domain.getIdcliente())
                .cantidad(domain.getCantidad())
                .build();
    }
}
