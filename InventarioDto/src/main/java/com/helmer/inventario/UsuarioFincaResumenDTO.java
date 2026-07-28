package com.helmer.inventario;

public class UsuarioFincaResumenDTO {

    private String correo;
    private String nombreCompleto;
    private String cedula;
    private String telefono;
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
        private final UsuarioFincaResumenDTO dto = new UsuarioFincaResumenDTO();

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

        public Builder cedula(String cedula) {
            dto.setCedula(cedula);
            return this;
        }

        public Builder telefono(String telefono) {
            dto.setTelefono(telefono);
            return this;
        }

        public Builder activo(boolean activo) {
            dto.setActivo(activo);
            return this;
        }

        public UsuarioFincaResumenDTO build() {
            return dto;
        }
    }
}
