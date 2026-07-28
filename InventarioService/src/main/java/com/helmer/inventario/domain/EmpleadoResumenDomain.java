package com.helmer.inventario.domain;

/**
 * Vista de solo lectura de un empleado tal como vive en Keycloak (nunca
 * incluye la contraseña; Keycloak no la devuelve). "rol" puede venir null si
 * la cuenta no tiene ninguno de los roles reconocibles asignado.
 */
public class EmpleadoResumenDomain {

    private final String correo;
    private final String nombreCompleto;
    private final String rol;
    private final boolean activo;

    public EmpleadoResumenDomain(String correo, String nombreCompleto, String rol, boolean activo) {
        this.correo = correo;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.activo = activo;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }
}
