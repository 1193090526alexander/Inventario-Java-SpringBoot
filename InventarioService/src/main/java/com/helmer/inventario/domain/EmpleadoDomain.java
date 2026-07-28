package com.helmer.inventario.domain;

import java.util.UUID;

/**
 * Representa la solicitud de crear la cuenta de acceso de un empleado interno
 * de una empresa (rol USUARIO, PRODUCCION o CALIDAD en Keycloak). No es una
 * entidad persistida en nuestra base de datos: Keycloak es el dueño de la
 * cuenta y su contraseña; nosotros solo orquestamos su creación (ver
 * RegistrarEmpleadoUseCase y KeycloakAdminClient). El idempresa nunca lo elige
 * quien llama: siempre sale de ContextoUsuarioActual.idempresaEfectiva() del
 * ADMIN que está creando el empleado.
 */
public class EmpleadoDomain {

    private final UUID idempresa;
    private final String nombreCompleto;
    private final String correo;
    private final String contrasena;
    private final String rol;

    private EmpleadoDomain(Builder builder) {
        this.idempresa = builder.idempresa;
        this.nombreCompleto = builder.nombreCompleto;
        this.correo = builder.correo;
        this.contrasena = builder.contrasena;
        this.rol = builder.rol;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public String getRol() {
        return rol;
    }

    public static class Builder {
        private UUID idempresa;
        private String nombreCompleto;
        private String correo;
        private String contrasena;
        private String rol;

        private Builder() {
        }

        public Builder idempresa(UUID idempresa) {
            this.idempresa = idempresa;
            return this;
        }

        public Builder nombreCompleto(String nombreCompleto) {
            this.nombreCompleto = nombreCompleto;
            return this;
        }

        public Builder correo(String correo) {
            this.correo = correo;
            return this;
        }

        public Builder contrasena(String contrasena) {
            this.contrasena = contrasena;
            return this;
        }

        public Builder rol(String rol) {
            this.rol = rol;
            return this;
        }

        public EmpleadoDomain build() {
            return new EmpleadoDomain(this);
        }
    }
}
