package com.helmer.inventario.mapper.sede;

import com.helmer.inventario.MunicipioDTO;
import com.helmer.inventario.SedeDTO;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.domain.SedeDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import com.helmer.inventario.mapper.municipio.MunicipioDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class SedeDtoMapper implements GenericDtoMapper<SedeDTO, SedeDomain> {

    private final MunicipioDtoMapper municipioDtoMapper;

    public SedeDtoMapper(MunicipioDtoMapper municipioDtoMapper) {
        this.municipioDtoMapper = municipioDtoMapper;
    }

    /**
     * Usado al registrar una sede de forma manual: sin importar lo que traiga el
     * DTO, la sede nunca nace principal por este camino, porque la única sede
     * principal de un cliente es la que se crea automáticamente junto con él
     * (ver RegistrarSedePrincipalUseCase). El municipio se deja como referencia
     * (solo id) para que el caso de uso la hidrate contra su propio repositorio.
     */
    @Override
    public SedeDomain toDomain(SedeDTO dto) {
        if (dto == null) {
            return null;
        }

        return SedeDomain.builder()
                .nombresede(dto.getNombresede())
                .municipio(municipioReferencia(dto.getMunicipio()))
                .direccion(dto.getDireccion())
                .referenciaespecifica(dto.getReferenciaespecifica())
                .nombrecontacto(dto.getNombrecontacto())
                .telefonocontacto(dto.getTelefonocontacto())
                .correocontacto(dto.getCorreocontacto())
                .principal(false)
                .idcliente(dto.getIdcliente())
                .build();
    }

    @Override
    public SedeDTO toDto(SedeDomain domain) {
        if (domain == null) {
            return null;
        }

        return SedeDTO.builder()
                .idsede(domain.getIdsede())
                .nombresede(domain.getNombresede())
                .municipio(municipioDtoMapper.toDto(domain.getMunicipio()))
                .direccion(domain.getDireccion())
                .referenciaespecifica(domain.getReferenciaespecifica())
                .nombrecontacto(domain.getNombrecontacto())
                .telefonocontacto(domain.getTelefonocontacto())
                .correocontacto(domain.getCorreocontacto())
                .principal(domain.isPrincipal())
                .idcliente(domain.getIdcliente())
                .build();
    }

    private MunicipioDomain municipioReferencia(MunicipioDTO municipioDTO) {
        if (municipioDTO == null) {
            return null;
        }
        return MunicipioDomain.reconstruir(municipioDTO.getIdmunicipio(), null, null);
    }
}
