package com.helmer.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class SedeDTO {

    private UUID idsede;

    @NotBlank(message = "El nombre de la sede es obligatorio")
    private String nombresede;

    @NotNull(message = "Debe seleccionar un municipio para la sede")
    private MunicipioDTO municipio;

    @NotBlank(message = "La dirección de la sede es obligatoria")
    private String direccion;

    private String referenciaespecifica;

    @NotBlank(message = "El nombre del contacto de la sede es obligatorio")
    private String nombrecontacto;

    @NotBlank(message = "El teléfono del contacto de la sede es obligatorio")
    private String telefonocontacto;

    @NotBlank(message = "El correo del contacto de la sede es obligatorio")
    private String correocontacto;

    private boolean principal;

    @NotNull(message = "Debe indicar a qué cliente pertenece la sede")
    private UUID idcliente;

    public UUID getIdsede() {
        return idsede;
    }

    public void setIdsede(UUID idsede) {
        this.idsede = idsede;
    }

    public String getNombresede() {
        return nombresede;
    }

    public void setNombresede(String nombresede) {
        this.nombresede = nombresede;
    }

    public MunicipioDTO getMunicipio() {
        return municipio;
    }

    public void setMunicipio(MunicipioDTO municipio) {
        this.municipio = municipio;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getReferenciaespecifica() {
        return referenciaespecifica;
    }

    public void setReferenciaespecifica(String referenciaespecifica) {
        this.referenciaespecifica = referenciaespecifica;
    }

    public String getNombrecontacto() {
        return nombrecontacto;
    }

    public void setNombrecontacto(String nombrecontacto) {
        this.nombrecontacto = nombrecontacto;
    }

    public String getTelefonocontacto() {
        return telefonocontacto;
    }

    public void setTelefonocontacto(String telefonocontacto) {
        this.telefonocontacto = telefonocontacto;
    }

    public String getCorreocontacto() {
        return correocontacto;
    }

    public void setCorreocontacto(String correocontacto) {
        this.correocontacto = correocontacto;
    }

    public boolean isPrincipal() {
        return principal;
    }

    public void setPrincipal(boolean principal) {
        this.principal = principal;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder de conveniencia para armar el DTO en código (mappers, pruebas) sin
     * depender del orden de los setters. No reemplaza los setters: Jackson sigue
     * usando el constructor vacío y los setters para (de)serializar el JSON.
     */
    public static class Builder {
        private final SedeDTO dto = new SedeDTO();

        private Builder() {
        }

        public Builder idsede(UUID idsede) {
            dto.setIdsede(idsede);
            return this;
        }

        public Builder nombresede(String nombresede) {
            dto.setNombresede(nombresede);
            return this;
        }

        public Builder municipio(MunicipioDTO municipio) {
            dto.setMunicipio(municipio);
            return this;
        }

        public Builder direccion(String direccion) {
            dto.setDireccion(direccion);
            return this;
        }

        public Builder referenciaespecifica(String referenciaespecifica) {
            dto.setReferenciaespecifica(referenciaespecifica);
            return this;
        }

        public Builder nombrecontacto(String nombrecontacto) {
            dto.setNombrecontacto(nombrecontacto);
            return this;
        }

        public Builder telefonocontacto(String telefonocontacto) {
            dto.setTelefonocontacto(telefonocontacto);
            return this;
        }

        public Builder correocontacto(String correocontacto) {
            dto.setCorreocontacto(correocontacto);
            return this;
        }

        public Builder principal(boolean principal) {
            dto.setPrincipal(principal);
            return this;
        }

        public Builder idcliente(UUID idcliente) {
            dto.setIdcliente(idcliente);
            return this;
        }

        public SedeDTO build() {
            return dto;
        }
    }
}
