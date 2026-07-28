package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class RegistroEmpresaDTO {

    @NotBlank(message = "El nombre de la empresa es obligatorio")
    private String nombreEmpresa;

    @NotEmpty(message = "Debe habilitar al menos un módulo")
    private List<String> modulos;

    @NotBlank(message = "El nombre del primer administrador es obligatorio")
    private String nombreCompletoAdmin;

    @NotBlank(message = "El correo del primer administrador es obligatorio")
    private String correoAdmin;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String contrasenaAdmin;

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public List<String> getModulos() {
        return modulos;
    }

    public void setModulos(List<String> modulos) {
        this.modulos = modulos;
    }

    public String getNombreCompletoAdmin() {
        return nombreCompletoAdmin;
    }

    public void setNombreCompletoAdmin(String nombreCompletoAdmin) {
        this.nombreCompletoAdmin = nombreCompletoAdmin;
    }

    public String getCorreoAdmin() {
        return correoAdmin;
    }

    public void setCorreoAdmin(String correoAdmin) {
        this.correoAdmin = correoAdmin;
    }

    public String getContrasenaAdmin() {
        return contrasenaAdmin;
    }

    public void setContrasenaAdmin(String contrasenaAdmin) {
        this.contrasenaAdmin = contrasenaAdmin;
    }
}
