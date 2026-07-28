package com.helmer.inventario.domain;

import java.util.UUID;

/**
 * Representa la solicitud de crear la cuenta de acceso de una persona de una
 * finca (rol CLIENTE en Keycloak). No es una entidad persistida en nuestra
 * base de datos: Keycloak es el dueño de la cuenta y su contraseña; nosotros
 * solo orquestamos su creación (ver RegistrarUsuarioFincaUseCase y
 * KeycloakAdminClient).
 */
public class UsuarioFincaDomain {

    private final UUID idcliente;
    private final String nombreCompleto;
    private final String cedula;
    private final String telefono;
    private final String correo;
    private final String contrasena;

    private UsuarioFincaDomain(Builder builder) {
        this.idcliente = builder.idcliente;
        this.nombreCompleto = builder.nombreCompleto;
        this.cedula = builder.cedula;
        this.telefono = builder.telefono;
        this.correo = builder.correo;
        this.contrasena = builder.contrasena;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCedula() {
        return cedula;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public static class Builder {
        private UUID idcliente;
        private String nombreCompleto;
        private String cedula;
        private String telefono;
        private String correo;
        private String contrasena;

        private Builder() {
        }

        public Builder idcliente(UUID idcliente) {
            this.idcliente = idcliente;
            return this;
        }

        public Builder nombreCompleto(String nombreCompleto) {
            this.nombreCompleto = nombreCompleto;
            return this;
        }

        public Builder cedula(String cedula) {
            this.cedula = cedula;
            return this;
        }

        public Builder telefono(String telefono) {
            this.telefono = telefono;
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

        public UsuarioFincaDomain build() {
            return new UsuarioFincaDomain(this);
        }
    }
}
