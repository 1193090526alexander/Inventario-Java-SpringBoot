package com.helmer.inventario.mapper.demanda;

import com.helmer.inventario.DemandaCepaDTO;
import com.helmer.inventario.DemandaDetalleDTO;
import com.helmer.inventario.domain.DemandaCepaDomain;
import com.helmer.inventario.domain.DemandaDetalleDomain;
import com.helmer.inventario.mapper.cepa.CepaDtoMapper;
import com.helmer.inventario.mapper.kardex.KardexDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class DemandaCepaDtoMapper {

    private final CepaDtoMapper cepaDtoMapper;
    private final KardexDtoMapper kardexDtoMapper;

    public DemandaCepaDtoMapper(CepaDtoMapper cepaDtoMapper, KardexDtoMapper kardexDtoMapper) {
        this.cepaDtoMapper = cepaDtoMapper;
        this.kardexDtoMapper = kardexDtoMapper;
    }

    public DemandaCepaDTO toDto(DemandaCepaDomain domain) {
        if (domain == null) {
            return null;
        }

        return DemandaCepaDTO.builder()
                .cepa(cepaDtoMapper.toDto(domain.getCepa()))
                .cantidadPendiente(domain.getCantidadPendiente())
                .pendientes(domain.getPendientes().stream().map(this::toDto).toList())
                .disponible(domain.getDisponible().stream().map(kardexDtoMapper::toDto).toList())
                .build();
    }

    private DemandaDetalleDTO toDto(DemandaDetalleDomain domain) {
        return DemandaDetalleDTO.builder()
                .iddetalle(domain.getIddetalle())
                .idpedido(domain.getIdpedido())
                .idcliente(domain.getIdcliente())
                .cantidad(domain.getCantidad())
                .build();
    }
}
