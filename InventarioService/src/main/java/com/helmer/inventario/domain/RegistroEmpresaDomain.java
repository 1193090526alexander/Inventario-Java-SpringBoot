package com.helmer.inventario.domain;

import java.util.List;

/**
 * Solicitud de alta de una empresa nueva por parte de un SUPERADMIN de
 * HEXORA: crea la fila de la empresa con sus módulos habilitados y, en
 * Keycloak, la cuenta del primer usuario ADMIN de esa empresa (ver
 * KeycloakAdminClient.crearUsuarioAdminEmpresa). Igual que UsuarioFincaDomain,
 * esto no persiste la contraseña — Keycloak es el dueño de esa cuenta.
 */
public class RegistroEmpresaDomain {

    private final String nombreEmpresa;
    private final List<String> modulos;
    private final String nombreCompletoAdmin;
    private final String correoAdmin;
    private final String contrasenaAdmin;

    private RegistroEmpresaDomain(Builder builder) {
        this.nombreEmpresa = builder.nombreEmpresa;
        this.modulos = builder.modulos;
        this.nombreCompletoAdmin = builder.nombreCompletoAdmin;
        this.correoAdmin = builder.correoAdmin;
        this.contrasenaAdmin = builder.contrasenaAdmin;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public List<String> getModulos() {
        return modulos;
    }

    public String getNombreCompletoAdmin() {
        return nombreCompletoAdmin;
    }

    public String getCorreoAdmin() {
        return correoAdmin;
    }

    public String getContrasenaAdmin() {
        return contrasenaAdmin;
    }

    public static class Builder {
        private String nombreEmpresa;
        private List<String> modulos;
        private String nombreCompletoAdmin;
        private String correoAdmin;
        private String contrasenaAdmin;

        private Builder() {
        }

        public Builder nombreEmpresa(String nombreEmpresa) {
            this.nombreEmpresa = nombreEmpresa;
            return this;
        }

        public Builder modulos(List<String> modulos) {
            this.modulos = modulos;
            return this;
        }

        public Builder nombreCompletoAdmin(String nombreCompletoAdmin) {
            this.nombreCompletoAdmin = nombreCompletoAdmin;
            return this;
        }

        public Builder correoAdmin(String correoAdmin) {
            this.correoAdmin = correoAdmin;
            return this;
        }

        public Builder contrasenaAdmin(String contrasenaAdmin) {
            this.contrasenaAdmin = contrasenaAdmin;
            return this;
        }

        public RegistroEmpresaDomain build() {
            return new RegistroEmpresaDomain(this);
        }
    }
}
