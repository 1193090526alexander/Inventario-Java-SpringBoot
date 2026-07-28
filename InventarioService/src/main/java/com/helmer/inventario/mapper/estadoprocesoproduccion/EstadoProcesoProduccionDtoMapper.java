package com.helmer.inventario.mapper.estadoprocesoproduccion;

import com.helmer.inventario.EstadoProcesoProduccionDTO;
import com.helmer.inventario.domain.EstadoProcesoProduccionDomain;
import org.springframework.stereotype.Component;

@Component
public class EstadoProcesoProduccionDtoMapper {

    public EstadoProcesoProduccionDomain toDomain(EstadoProcesoProduccionDTO dto) {
        if (dto == null) {
            return null;
        }

        return EstadoProcesoProduccionDomain.builder()
                .convencion(dto.getConvencion())
                .significado(dto.getSignificado())
                .build();
    }

    public EstadoProcesoProduccionDTO toDto(EstadoProcesoProduccionDomain domain) {
        if (domain == null) {
            return null;
        }

        return EstadoProcesoProduccionDTO.builder()
                .id(domain.getId())
                .convencion(domain.getConvencion())
                .significado(domain.getSignificado())
                .build();
    }
}
