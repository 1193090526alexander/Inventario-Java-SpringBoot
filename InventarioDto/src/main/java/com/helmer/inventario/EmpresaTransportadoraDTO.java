package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.UUID;

public class EmpresaTransportadoraDTO {

    private UUID idempresatransportadora;

    @NotBlank(message = "El nombre de la transportadora es obligatorio")
    private String nombre;

    @NotBlank(message = "El NIT es obligatorio")
    private String nit;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    private String correo;
    private boolean activa;
    private List<SedeTransportadoraDTO> sedes;

    public UUID getIdempresatransportadora() {
        return idempresatransportadora;
    }

    public void setIdempresatransportadora(UUID idempresatransportadora) {
        this.idempresatransportadora = idempresatransportadora;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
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

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public List<SedeTransportadoraDTO> getSedes() {
        return sedes;
    }

    public void setSedes(List<SedeTransportadoraDTO> sedes) {
        this.sedes = sedes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final EmpresaTransportadoraDTO dto = new EmpresaTransportadoraDTO();

        private Builder() {
        }

        public Builder idempresatransportadora(UUID v) {
            dto.setIdempresatransportadora(v);
            return this;
        }

        public Builder nombre(String v) {
            dto.setNombre(v);
            return this;
        }

        public Builder nit(String v) {
            dto.setNit(v);
            return this;
        }

        public Builder telefono(String v) {
            dto.setTelefono(v);
            return this;
        }

        public Builder correo(String v) {
            dto.setCorreo(v);
            return this;
        }

        public Builder activa(boolean v) {
            dto.setActiva(v);
            return this;
        }

        public Builder sedes(List<SedeTransportadoraDTO> v) {
            dto.setSedes(v);
            return this;
        }

        public EmpresaTransportadoraDTO build() {
            return dto;
        }
    }
}
