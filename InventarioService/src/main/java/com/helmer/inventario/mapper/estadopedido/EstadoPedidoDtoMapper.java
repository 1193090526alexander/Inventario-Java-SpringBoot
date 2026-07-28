package com.helmer.inventario.mapper.estadopedido;

import com.helmer.inventario.EstadoPedidoDTO;
import com.helmer.inventario.domain.EstadoPedidoDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class EstadoPedidoDtoMapper implements GenericDtoMapper<EstadoPedidoDTO, EstadoPedidoDomain> {

    @Override
    public EstadoPedidoDomain toDomain(EstadoPedidoDTO dto) {
        if (dto == null) {
            return null;
        }

        return EstadoPedidoDomain.builder()
                .nombre(dto.getNombre())
                .build();
    }

    @Override
    public EstadoPedidoDTO toDto(EstadoPedidoDomain domain) {
        if (domain == null) {
            return null;
        }

        return EstadoPedidoDTO.builder()
                .idestadopedido(domain.getIdestadopedido())
                .nombre(domain.getNombre())
                .build();
    }
}
