package com.helmer.inventario.mapper.usuariofinca;

import com.helmer.inventario.UsuarioFincaDTO;
import com.helmer.inventario.UsuarioFincaResumenDTO;
import com.helmer.inventario.domain.UsuarioFincaDomain;
import com.helmer.inventario.domain.UsuarioFincaResumenDomain;
import org.springframework.stereotype.Component;

/**
 * No implementa GenericDtoMapper: no existe un único par toDomain/toDto con
 * sentido aquí, porque el usuario de finca no se vuelve a leer desde nuestro
 * backend en el mismo formato en el que se crea (vive en Keycloak, no en
 * nuestra base de datos; lo que se puede leer de vuelta es un resumen).
 */
@Component
public class UsuarioFincaDtoMapper {

    public UsuarioFincaDomain toDomain(UsuarioFincaDTO dto) {
        if (dto == null) {
            return null;
        }

        return UsuarioFincaDomain.builder()
                .idcliente(dto.getIdcliente())
                .nombreCompleto(dto.getNombreCompleto())
                .cedula(dto.getCedula())
                .telefono(dto.getTelefono())
                .correo(dto.getCorreo())
                .contrasena(dto.getContrasena())
                .build();
    }

    public UsuarioFincaResumenDTO toResumenDto(UsuarioFincaResumenDomain domain) {
        if (domain == null) {
            return null;
        }

        return UsuarioFincaResumenDTO.builder()
                .correo(domain.getCorreo())
                .nombreCompleto(domain.getNombreCompleto())
                .cedula(domain.getCedula())
                .telefono(domain.getTelefono())
                .activo(domain.isActivo())
                .build();
    }
}
