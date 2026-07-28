package com.helmer.inventario;

public class EmpleadoResumenDTO {

    private String correo;
    private String nombreCompleto;
    private String rol;
    private boolean activo;

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final EmpleadoResumenDTO dto = new EmpleadoResumenDTO();

        private Builder() {
        }

        public Builder correo(String correo) {
            dto.setCorreo(correo);
            return this;
        }

        public Builder nombreCompleto(String nombreCompleto) {
            dto.setNombreCompleto(nombreCompleto);
            return this;
        }

        public Builder rol(String rol) {
            dto.setRol(rol);
            return this;
        }

        public Builder activo(boolean activo) {
            dto.setActivo(activo);
            return this;
        }

        public EmpleadoResumenDTO build() {
            return dto;
        }
    }
}
