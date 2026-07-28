package com.helmer.inventario.mapper.tpocultivo;


import com.helmer.inventario.TipoCultivoDTO;
import com.helmer.inventario.domain.TipoCultivoDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class TipoCultivoDtoMapper implements GenericDtoMapper<TipoCultivoDTO, TipoCultivoDomain> {


    @Override
    public TipoCultivoDomain toDomain(TipoCultivoDTO dto) {
        if (dto == null) {
            return null;
        }

        // ✅ Usar método del dominio
        return TipoCultivoDomain.crear(dto.getTipo());
    }

    @Override
    public TipoCultivoDTO toDto(TipoCultivoDomain domain) {

        if (domain == null) {
            return null;
        }

        TipoCultivoDTO dto = new TipoCultivoDTO();
        dto.setIdtipocultivo(domain.getIdtipocultivo());
        dto.setTipo(domain.getTipo());

        return dto;
    }
}
