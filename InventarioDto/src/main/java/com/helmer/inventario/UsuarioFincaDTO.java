package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class UsuarioFincaDTO {

    @NotNull(message = "Debe indicar a qué finca pertenece este usuario")
    private UUID idcliente;

    @NotBlank(message = "El nombre completo es obligatorio")
    private String nombreCompleto;

    @NotBlank(message = "La cédula es obligatoria")
    private String cedula;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    @NotBlank(message = "El correo es obligatorio")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    private String contrasena;

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final UsuarioFincaDTO dto = new UsuarioFincaDTO();

        private Builder() {
        }

        public Builder idcliente(UUID idcliente) {
            dto.setIdcliente(idcliente);
            return this;
        }

        public Builder nombreCompleto(String nombreCompleto) {
            dto.setNombreCompleto(nombreCompleto);
            return this;
        }

        public Builder cedula(String cedula) {
            dto.setCedula(cedula);
            return this;
        }

        public Builder telefono(String telefono) {
            dto.setTelefono(telefono);
            return this;
        }

        public Builder correo(String correo) {
            dto.setCorreo(correo);
            return this;
        }

        public Builder contrasena(String contrasena) {
            dto.setContrasena(contrasena);
            return this;
        }

        public UsuarioFincaDTO build() {
            return dto;
        }
    }
}
