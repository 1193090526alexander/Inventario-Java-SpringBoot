package com.helmer.inventario.mapper.estadoproduccion;

import com.helmer.inventario.EstadoProduccionDTO;
import com.helmer.inventario.domain.EstadoProduccionDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class EstadoProduccionDtoMapper implements GenericDtoMapper<EstadoProduccionDTO, EstadoProduccionDomain> {

    @Override
    public EstadoProduccionDomain toDomain(EstadoProduccionDTO dto) {
        if (dto == null) {
            return null;
        }

        return EstadoProduccionDomain.builder()
                .nombre(dto.getNombre())
                .build();
    }

    @Override
    public EstadoProduccionDTO toDto(EstadoProduccionDomain domain) {
        if (domain == null) {
            return null;
        }

        return EstadoProduccionDTO.builder()
                .idestadoproduccion(domain.getIdestadoproduccion())
                .nombre(domain.getNombre())
                .build();
    }
}
