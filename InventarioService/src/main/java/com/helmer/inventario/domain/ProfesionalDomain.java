package com.helmer.inventario.domain;

import java.util.UUID;

/**
 * Un usuario ADMIN/USUARIO de Keycloak elegible para ejecutar una
 * producción. No hay tabla local de empleados: esto se arma en runtime
 * consultando la Admin REST API de Keycloak por rol (ver
 * KeycloakAdminClient.listarUsuariosPorRol).
 */
public class ProfesionalDomain {

    private final UUID id;
    private final String nombreCompleto;
    private final String correo;

    public ProfesionalDomain(UUID id, String nombreCompleto, String correo) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
    }

    public UUID getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }
}
