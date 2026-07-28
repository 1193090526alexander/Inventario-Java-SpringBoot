package com.helmer.inventario.mapper.departmento;


import com.helmer.inventario.DepartamentoDTO;
import com.helmer.inventario.domain.DepartamentoDomain;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import com.helmer.inventario.mapper.pais.PaisDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class DepartamentoDtoMapper implements GenericDtoMapper<DepartamentoDTO, DepartamentoDomain> {

    private final PaisDtoMapper paisDtoMapper;

    public DepartamentoDtoMapper(PaisDtoMapper paisDtoMapper) {
        this.paisDtoMapper = paisDtoMapper;
    }

    @Override
    public DepartamentoDomain toDomain(DepartamentoDTO dto) {
        if (dto == null) {
            return null;
        }
        PaisDomain paisDomain = paisDtoMapper.toDomain(dto.getPais());

        // ✅ Usar método del dominio
        return DepartamentoDomain.crear(
                dto.getNombre(),
                paisDomain);
    }

    @Override
    public DepartamentoDTO toDto(DepartamentoDomain domain) {

        if (domain == null) {
            return null;
        }

        DepartamentoDTO dto = new DepartamentoDTO();
        dto.setIddepartamento(domain.getIddepartamento());
        dto.setNombre(domain.getNombre());
        dto.setPais(paisDtoMapper.toDto(domain.getPais()));

        return dto;
    }
}
