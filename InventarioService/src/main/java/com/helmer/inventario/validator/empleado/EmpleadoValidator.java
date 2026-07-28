package com.helmer.inventario.validator.empleado;

import com.helmer.inventario.domain.EmpleadoDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class EmpleadoValidator {

    private static final int LONGITUD_MINIMA_NOMBRE = 3;
    private static final int LONGITUD_MAXIMA_NOMBRE = 150;
    private static final int LONGITUD_MINIMA_CONTRASENA = 8;
    private static final String SOLO_LETRAS_Y_ESPACIOS = "^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$";
    private static final String FORMATO_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    /** ADMIN no se crea desde esta pantalla (tiene su propio flujo al
     * registrar la empresa); CLIENTE/SUPERADMIN tampoco son "empleados". */
    private static final Set<String> ROLES_VALIDOS = Set.of("USUARIO", "PRODUCCION", "CALIDAD");

    public void validarCrear(EmpleadoDomain domain) {
        validarDominio(domain);
        validarEmpresa(domain.getIdempresa());
        validarNombreCompleto(domain.getNombreCompleto());
        validarCorreo(domain.getCorreo());
        validarContrasena(domain.getContrasena());
        validarRol(domain.getRol());
    }

    private void validarDominio(EmpleadoDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de empleado llegó nulo",
                    "Los datos del empleado son obligatorios"
            );
        }
    }

    private void validarEmpresa(Object idempresa) {
        if (idempresa == null) {
            throw ServiceCustomException.createTechnicalException(
                    "El idempresa del empleado llegó nulo: la sesión del ADMIN no tiene empresa resuelta"
            );
        }
    }

    private void validarNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre completo del empleado llegó vacío o nulo",
                    "El nombre completo es obligatorio"
            );
        }
        if (!nombreCompleto.trim().matches(SOLO_LETRAS_Y_ESPACIOS)) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre completo contiene caracteres inválidos: " + nombreCompleto,
                    "El nombre completo solo debe contener letras y espacios"
            );
        }
        if (nombreCompleto.trim().length() < LONGITUD_MINIMA_NOMBRE || nombreCompleto.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre completo tiene una longitud inválida",
                    "El nombre completo debe tener entre " + LONGITUD_MINIMA_NOMBRE + " y " + LONGITUD_MAXIMA_NOMBRE + " caracteres"
            );
        }
        if (nombreCompleto.trim().split("\\s+").length < 2) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre completo no tiene apellido: " + nombreCompleto,
                    "Debe indicar nombre y apellido"
            );
        }
    }

    private void validarCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El correo del empleado llegó vacío o nulo",
                    "El correo es obligatorio"
            );
        }
        if (!correo.trim().matches(FORMATO_EMAIL)) {
            throw ServiceCustomException.createBusinessException(
                    "El correo tiene un formato inválido: " + correo,
                    "El correo tiene un formato inválido"
            );
        }
    }

    private void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "La contraseña del empleado llegó vacía o nula",
                    "La contraseña es obligatoria"
            );
        }
        if (contrasena.length() < LONGITUD_MINIMA_CONTRASENA) {
            throw ServiceCustomException.createBusinessException(
                    "La contraseña del empleado es demasiado corta",
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_CONTRASENA + " caracteres"
            );
        }
    }

    private void validarRol(String rol) {
        if (rol == null || rol.isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "El rol del empleado llegó vacío o nulo",
                    "Debe indicar el rol del empleado"
            );
        }
        if (!ROLES_VALIDOS.contains(rol)) {
            throw ServiceCustomException.createBusinessException(
                    "Rol de empleado desconocido: " + rol,
                    "El rol \"" + rol + "\" no es válido"
            );
        }
    }
}
