package com.helmer.inventario.mapper.empresa;

import com.helmer.inventario.EmpresaDTO;
import com.helmer.inventario.RegistroEmpresaDTO;
import com.helmer.inventario.domain.EmpresaDomain;
import com.helmer.inventario.domain.RegistroEmpresaDomain;
import org.springframework.stereotype.Component;

/**
 * No implementa GenericDtoMapper: el alta de empresa (RegistroEmpresaDTO,
 * incluye los datos del primer admin) y la lectura de una empresa ya
 * registrada (EmpresaDTO) no son la misma forma, igual que pasa con
 * UsuarioFincaDtoMapper.
 */
@Component
public class EmpresaDtoMapper {

    public RegistroEmpresaDomain toRegistroDomain(RegistroEmpresaDTO dto) {
        if (dto == null) {
            return null;
        }

        return RegistroEmpresaDomain.builder()
                .nombreEmpresa(dto.getNombreEmpresa())
                .modulos(dto.getModulos())
                .nombreCompletoAdmin(dto.getNombreCompletoAdmin())
                .correoAdmin(dto.getCorreoAdmin())
                .contrasenaAdmin(dto.getContrasenaAdmin())
                .build();
    }

    public EmpresaDTO toDto(EmpresaDomain domain) {
        if (domain == null) {
            return null;
        }

        return new EmpresaDTO(domain.getIdempresa(), domain.getNombre(), domain.isActivo(), domain.getModulos());
    }
}
