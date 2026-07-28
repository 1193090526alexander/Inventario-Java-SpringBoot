package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class EmpleadoDTO {

    /** Nunca lo elige quien llama: RegistrarEmpleadoController lo sobrescribe
     * siempre con contextoUsuarioActual.idempresaEfectiva() antes de pasarlo
     * al facade, igual que RegistrarPedidoController hace con idcliente. */
    private UUID idempresa;

    @NotBlank(message = "El nombre completo es obligatorio")
    private String nombreCompleto;

    @NotBlank(message = "El correo es obligatorio")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    private String contrasena;

    @NotBlank(message = "Debe indicar el rol del empleado")
    private String rol;

    public UUID getIdempresa() {
        return idempresa;
    }

    public void setIdempresa(UUID idempresa) {
        this.idempresa = idempresa;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
