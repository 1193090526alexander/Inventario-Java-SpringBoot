package com.helmer.inventario.mapper.cliente;

import com.helmer.inventario.ClienteDTO;
import com.helmer.inventario.MunicipioDTO;
import com.helmer.inventario.TipoCultivoDTO;
import com.helmer.inventario.domain.ClienteDomain;
import com.helmer.inventario.domain.MunicipioDomain;
import com.helmer.inventario.domain.TipoCultivoDomain;
import com.helmer.inventario.mapper.GenericDtoMapper;
import com.helmer.inventario.mapper.municipio.MunicipioDtoMapper;
import com.helmer.inventario.mapper.tpocultivo.TipoCultivoDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class ClienteDtoMapper implements GenericDtoMapper<ClienteDTO, ClienteDomain> {

    private final MunicipioDtoMapper mapperDtoMunicipio;
    private final TipoCultivoDtoMapper mapperDtoTipoCultivo;

    public ClienteDtoMapper(MunicipioDtoMapper mapperDtoMunicipio, TipoCultivoDtoMapper mapperDtoTipoCultivo) {
        this.mapperDtoMunicipio = mapperDtoMunicipio;
        this.mapperDtoTipoCultivo = mapperDtoTipoCultivo;
    }

    /**
     * Usado al registrar un cliente nuevo: el municipio y el tipo de cultivo se
     * dejan como una referencia (solo id) que el caso de uso hidrata contra su
     * propio repositorio, y estado/bloqueo de cartera los fija el dominio.
     */
    @Override
    public ClienteDomain toDomain(ClienteDTO dto) {
        if (dto == null) {
            return null;
        }

        return ClienteDomain.crear(
                dto.getFinca(),
                dto.getNit(),
                dto.getContacto(),
                dto.getEmail(),
                dto.getRepresentantelegal(),
                dto.getCorreorepresentantelegal(),
                dto.getDocumentorepresentante(),
                municipioReferencia(dto.getMunicipio()),
                dto.getDireccion(),
                dto.getFechainiciocontrato(),
                dto.getFechainicioproduccion(),
                tipoCultivoReferencia(dto.getTipoCultivo()),
                dto.isContratovigente()
        );
    }

    /**
     * Usado al actualizar un cliente existente: a diferencia de {@link #toDomain},
     * preserva el id y respeta estado/bloqueo de cartera tal como los envía el cliente,
     * ya que la actualización cubre todos los campos en una sola operación.
     */
    public ClienteDomain toDomainActualizar(ClienteDTO dto) {
        if (dto == null) {
            return null;
        }

        return ClienteDomain.reconstruir(
                dto.getIdcliente(),
                dto.getFinca(),
                dto.getNit(),
                dto.getContacto(),
                dto.getEmail(),
                dto.getRepresentantelegal(),
                dto.getCorreorepresentantelegal(),
                dto.getDocumentorepresentante(),
                municipioReferencia(dto.getMunicipio()),
                dto.getDireccion(),
                dto.getFechainiciocontrato(),
                dto.getFechainicioproduccion(),
                tipoCultivoReferencia(dto.getTipoCultivo()),
                dto.isContratovigente(),
                dto.isEstado(),
                dto.isBloqueo_cartera()
        );
    }

    @Override
    public ClienteDTO toDto(ClienteDomain domain) {
        if (domain == null) {
            return null;
        }

        ClienteDTO dto = new ClienteDTO();
        dto.setIdcliente(domain.getIdcliente());
        dto.setFinca(domain.getFinca());
        dto.setNit(domain.getNit());
        dto.setContacto(domain.getContacto());
        dto.setEmail(domain.getEmail());
        dto.setRepresentantelegal(domain.getRepresentantelegal());
        dto.setCorreorepresentantelegal(domain.getCorreorepresentantelegal());
        dto.setDocumentorepresentante(domain.getDocumentorepresentante());
        dto.setDireccion(domain.getDireccion());
        dto.setFechainiciocontrato(domain.getFechainiciocontrato());
        dto.setFechainicioproduccion(domain.getFechainicioproduccion());
        dto.setMunicipio(mapperDtoMunicipio.toDto(domain.getMunicipio()));
        dto.setTipoCultivo(mapperDtoTipoCultivo.toDto(domain.getTipoCultivo()));
        dto.setContratovigente(domain.isContratovigente());
        dto.setEstado(domain.isEstado());
        dto.setBloqueo_cartera(domain.isBloqueo_cartera());

        return dto;
    }

    private MunicipioDomain municipioReferencia(MunicipioDTO municipioDTO) {
        if (municipioDTO == null) {
            return null;
        }
        return MunicipioDomain.reconstruir(municipioDTO.getIdmunicipio(), null, null);
    }

    private TipoCultivoDomain tipoCultivoReferencia(TipoCultivoDTO tipoCultivoDTO) {
        if (tipoCultivoDTO == null) {
            return null;
        }
        return TipoCultivoDomain.reconstruir(tipoCultivoDTO.getIdtipocultivo(), null);
    }
}
