package com.helmer.inventario.mapper.pais;


import com.helmer.inventario.PaisDTO;
import com.helmer.inventario.domain.PaisDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class PaisDtoMapper implements GenericDtoMapper<PaisDTO, PaisDomain> {


    @Override
    public PaisDomain toDomain(PaisDTO dto) {
        if (dto == null) {
            return null;
        }

        // ✅ Usar método del dominio
        return PaisDomain.crear(dto.getNombre());
    }

    @Override
    public PaisDTO toDto(PaisDomain domain) {

        if (domain == null) {
            return null;
        }

        PaisDTO dto = new PaisDTO();
        dto.setIdpais(domain.getIdpais());
        dto.setNombre(domain.getNombre());

        return dto;
    }
}
