package com.helmer.inventario.validator.empresa;

import com.helmer.inventario.EmpresaRepository;
import com.helmer.inventario.domain.RegistroEmpresaDomain;
import com.helmer.inventario.service.ServiceCustomException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Los módulos válidos son, a propósito, los mismos nombres que ya usa el
 * menú del frontend (NAV_GROUPS en navConfig.ts) — no hay una tabla maestra
 * de módulos, así que esta lista es la única fuente de verdad en el backend
 * y debe mantenerse sincronizada a mano con NAV_GROUPS.
 */
@Component
public class EmpresaValidator {

    private static final int LONGITUD_MINIMA_CONTRASENA = 8;
    private static final String FORMATO_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final Set<String> MODULOS_VALIDOS = Set.of(
            "Catálogo", "Clientes", "Pedidos", "Demanda", "Producción", "Calidad", "Kardex", "Despachos", "Empresa"
    );

    private final EmpresaRepository empresaRepository;

    public EmpresaValidator(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    public void validarRegistro(RegistroEmpresaDomain domain) {
        validarDominio(domain);
        validarNombreEmpresa(domain.getNombreEmpresa());
        validarModulos(domain.getModulos());
        validarNombreCompletoAdmin(domain.getNombreCompletoAdmin());
        validarCorreoAdmin(domain.getCorreoAdmin());
        validarContrasenaAdmin(domain.getContrasenaAdmin());
    }

    public void validarModulos(List<String> modulos) {
        if (modulos == null || modulos.isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "La lista de módulos llegó vacía o nula",
                    "Debe habilitar al menos un módulo"
            );
        }
        for (String modulo : modulos) {
            if (!MODULOS_VALIDOS.contains(modulo)) {
                throw ServiceCustomException.createBusinessException(
                        "Módulo desconocido: " + modulo,
                        "El módulo \"" + modulo + "\" no existe"
                );
            }
        }
    }

    private void validarDominio(RegistroEmpresaDomain domain) {
        if (domain == null) {
            throw ServiceCustomException.createBusinessException(
                    "El dominio de registro de empresa llegó nulo",
                    "Los datos de la empresa son obligatorios"
            );
        }
    }

    private void validarNombreEmpresa(String nombreEmpresa) {
        if (nombreEmpresa == null || nombreEmpresa.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre de la empresa llegó vacío o nulo",
                    "El nombre de la empresa es obligatorio"
            );
        }
        if (empresaRepository.existsByNombreIgnoreCase(nombreEmpresa.trim())) {
            throw ServiceCustomException.createBusinessException(
                    "Ya existe una empresa registrada con ese nombre: " + nombreEmpresa,
                    "Ya existe una empresa registrada con ese nombre"
            );
        }
    }

    /**
     * Exige nombre Y apellido (al menos dos palabras): Keycloak requiere
     * "lastName" para dar por completa la cuenta (ver User Profile del
     * realm) — si solo se manda un nombre, la cuenta queda creada pero
     * inutilizable ("Account is not fully set up" al iniciar sesión), sin
     * ningún aviso visible hasta que el admin de la empresa intenta entrar.
     */
    private void validarNombreCompletoAdmin(String nombreCompletoAdmin) {
        if (nombreCompletoAdmin == null || nombreCompletoAdmin.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del admin de la empresa llegó vacío o nulo",
                    "El nombre del primer administrador es obligatorio"
            );
        }
        if (nombreCompletoAdmin.trim().split("\\s+").length < 2) {
            throw ServiceCustomException.createBusinessException(
                    "El nombre del admin de la empresa no tiene apellido: " + nombreCompletoAdmin,
                    "Debe indicar nombre y apellido del primer administrador"
            );
        }
    }

    private void validarCorreoAdmin(String correoAdmin) {
        if (correoAdmin == null || correoAdmin.trim().isEmpty()) {
            throw ServiceCustomException.createBusinessException(
                    "El correo del admin de la empresa llegó vacío o nulo",
                    "El correo del primer administrador es obligatorio"
            );
        }
        if (!correoAdmin.trim().matches(FORMATO_EMAIL)) {
            throw ServiceCustomException.createBusinessException(
                    "El correo del admin tiene un formato inválido: " + correoAdmin,
                    "El correo tiene un formato inválido"
            );
        }
    }

    private void validarContrasenaAdmin(String contrasenaAdmin) {
        if (contrasenaAdmin == null || contrasenaAdmin.isBlank()) {
            throw ServiceCustomException.createBusinessException(
                    "La contraseña del admin de la empresa llegó vacía o nula",
                    "La contraseña es obligatoria"
            );
        }
        if (contrasenaAdmin.length() < LONGITUD_MINIMA_CONTRASENA) {
            throw ServiceCustomException.createBusinessException(
                    "La contraseña del admin de la empresa es demasiado corta",
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_CONTRASENA + " caracteres"
            );
        }
    }
}
