package com.helmer.inventario.mapper.empleado;

import com.helmer.inventario.EmpleadoDTO;
import com.helmer.inventario.EmpleadoResumenDTO;
import com.helmer.inventario.domain.EmpleadoDomain;
import com.helmer.inventario.domain.EmpleadoResumenDomain;
import org.springframework.stereotype.Component;

/**
 * No implementa GenericDtoMapper: el empleado no se vuelve a leer desde
 * nuestro backend en el mismo formato en el que se crea (vive en Keycloak, no
 * en nuestra base de datos; lo que se puede leer de vuelta es un resumen).
 * Mismo patrón que UsuarioFincaDtoMapper.
 */
@Component
public class EmpleadoDtoMapper {

    public EmpleadoDomain toDomain(EmpleadoDTO dto) {
        if (dto == null) {
            return null;
        }

        return EmpleadoDomain.builder()
                .idempresa(dto.getIdempresa())
                .nombreCompleto(dto.getNombreCompleto())
                .correo(dto.getCorreo())
                .contrasena(dto.getContrasena())
                .rol(dto.getRol())
                .build();
    }

    public EmpleadoResumenDTO toResumenDto(EmpleadoResumenDomain domain) {
        if (domain == null) {
            return null;
        }

        return EmpleadoResumenDTO.builder()
                .correo(domain.getCorreo())
                .nombreCompleto(domain.getNombreCompleto())
                .rol(domain.getRol())
                .activo(domain.isActivo())
                .build();
    }
}
