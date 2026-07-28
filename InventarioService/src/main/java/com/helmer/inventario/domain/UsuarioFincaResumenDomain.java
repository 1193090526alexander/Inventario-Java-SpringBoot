package com.helmer.inventario.domain;

/**
 * Vista de solo lectura de un usuario de finca tal como vive en Keycloak
 * (nunca incluye la contraseña; Keycloak no la devuelve). Se usa para que un
 * ADMIN pueda revisar quién tiene acceso a una finca antes de editarla.
 */
public class UsuarioFincaResumenDomain {

    private final String correo;
    private final String nombreCompleto;
    private final String cedula;
    private final String telefono;
    private final boolean activo;

    public UsuarioFincaResumenDomain(String correo, String nombreCompleto, String cedula, String telefono, boolean activo) {
        this.correo = correo;
        this.nombreCompleto = nombreCompleto;
        this.cedula = cedula;
        this.telefono = telefono;
        this.activo = activo;
    }

    public String getCorreo() {
        return correo;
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

    public boolean isActivo() {
        return activo;
    }
}
