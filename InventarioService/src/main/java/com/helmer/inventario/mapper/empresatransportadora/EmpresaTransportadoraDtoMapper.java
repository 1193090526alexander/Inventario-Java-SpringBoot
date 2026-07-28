package com.helmer.inventario.mapper.empresatransportadora;

import com.helmer.inventario.EmpresaTransportadoraDTO;
import com.helmer.inventario.SedeTransportadoraDTO;
import com.helmer.inventario.domain.EmpresaTransportadoraDomain;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.domain.SedeTransportadoraDomain;
import com.helmer.inventario.mapper.municipio.MunicipioDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class EmpresaTransportadoraDtoMapper {

    private final MunicipioDtoMapper municipioDtoMapper;

    public EmpresaTransportadoraDtoMapper(MunicipioDtoMapper municipioDtoMapper) {
        this.municipioDtoMapper = municipioDtoMapper;
    }

    public EmpresaTransportadoraDomain toDomain(EmpresaTransportadoraDTO dto) {
        if (dto == null) {
            return null;
        }
        return EmpresaTransportadoraDomain.builder()
                .nombre(dto.getNombre())
                .nit(dto.getNit())
                .telefono(dto.getTelefono())
                .correo(dto.getCorreo())
                .activa(true)
                .build();
    }

    public EmpresaTransportadoraDTO toDto(EmpresaTransportadoraDomain domain) {
        if (domain == null) {
            return null;
        }
        return EmpresaTransportadoraDTO.builder()
                .idempresatransportadora(domain.getIdempresatransportadora())
                .nombre(domain.getNombre())
                .nit(domain.getNit())
                .telefono(domain.getTelefono())
                .correo(domain.getCorreo())
                .activa(domain.isActiva())
                .sedes(domain.getSedes().stream().map(this::toDtoSede).toList())
                .build();
    }

    /** El municipio llega como referencia (solo idmunicipio) — el caso de
     * uso resuelve el MunicipioEntity real contra el catálogo antes de
     * guardar, igual que hace PedidoDtoMapper con la sede de un pedido. */
    public SedeTransportadoraDomain toDomainSede(SedeTransportadoraDTO dto) {
        if (dto == null) {
            return null;
        }
        MunicipioDomain municipioReferencia = dto.getMunicipio() == null
                ? null
                : MunicipioDomain.reconstruir(dto.getMunicipio().getIdmunicipio(), null, null);
        return SedeTransportadoraDomain.builder()
                .idempresatransportadora(dto.getIdempresatransportadora())
                .nombresede(dto.getNombresede())
                .direccion(dto.getDireccion())
                .municipio(municipioReferencia)
                .telefono(dto.getTelefono())
                .personacontacto(dto.getPersonacontacto())
                .activa(true)
                .build();
    }

    public SedeTransportadoraDTO toDtoSede(SedeTransportadoraDomain domain) {
        if (domain == null) {
            return null;
        }
        return SedeTransportadoraDTO.builder()
                .idsedetransportadora(domain.getIdsedetransportadora())
                .idempresatransportadora(domain.getIdempresatransportadora())
                .nombresede(domain.getNombresede())
                .direccion(domain.getDireccion())
                .municipio(municipioDtoMapper.toDto(domain.getMunicipio()))
                .telefono(domain.getTelefono())
                .personacontacto(domain.getPersonacontacto())
                .activa(domain.isActiva())
                .build();
    }
}
