package com.helmer.inventario.domain;

import java.util.UUID;

/**
 * Representa una sede (finca/local) asociada a un cliente. Se construye siempre
 * mediante {@link Builder}: al registrar un cliente nuevo se crea una sede con
 * idsede nulo y principal=true (ver RegistrarSedePrincipalUseCase); al registrar
 * una sede de forma manual idsede también llega nulo pero principal siempre es
 * false, y al reconstruir desde la base de datos idsede y principal ya vienen
 * poblados con lo que haya persistido.
 */
public class SedeDomain {

    private final UUID idsede;
    private final String nombresede;
    private final MunicipioDomain municipio;
    private final String direccion;
    private final String referenciaespecifica;
    private final String nombrecontacto;
    private final String telefonocontacto;
    private final String correocontacto;
    private final boolean principal;
    private final UUID idcliente;

    private SedeDomain(Builder builder) {
        this.idsede = builder.idsede;
        this.nombresede = builder.nombresede;
        this.municipio = builder.municipio;
        this.direccion = builder.direccion;
        this.referenciaespecifica = builder.referenciaespecifica;
        this.nombrecontacto = builder.nombrecontacto;
        this.telefonocontacto = builder.telefonocontacto;
        this.correocontacto = builder.correocontacto;
        this.principal = builder.principal;
        this.idcliente = builder.idcliente;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdsede() {
        return idsede;
    }

    public String getNombresede() {
        return nombresede;
    }

    public MunicipioDomain getMunicipio() {
        return municipio;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getReferenciaespecifica() {
        return referenciaespecifica;
    }

    public String getNombrecontacto() {
        return nombrecontacto;
    }

    public String getTelefonocontacto() {
        return telefonocontacto;
    }

    public String getCorreocontacto() {
        return correocontacto;
    }

    public boolean isPrincipal() {
        return principal;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public static class Builder {
        private UUID idsede;
        private String nombresede;
        private MunicipioDomain municipio;
        private String direccion;
        private String referenciaespecifica;
        private String nombrecontacto;
        private String telefonocontacto;
        private String correocontacto;
        private boolean principal;
        private UUID idcliente;

        private Builder() {
        }

        public Builder idsede(UUID idsede) {
            this.idsede = idsede;
            return this;
        }

        public Builder nombresede(String nombresede) {
            this.nombresede = nombresede;
            return this;
        }

        public Builder municipio(MunicipioDomain municipio) {
            this.municipio = municipio;
            return this;
        }

        public Builder direccion(String direccion) {
            this.direccion = direccion;
            return this;
        }

        public Builder referenciaespecifica(String referenciaespecifica) {
            this.referenciaespecifica = referenciaespecifica;
            return this;
        }

        public Builder nombrecontacto(String nombrecontacto) {
            this.nombrecontacto = nombrecontacto;
            return this;
        }

        public Builder telefonocontacto(String telefonocontacto) {
            this.telefonocontacto = telefonocontacto;
            return this;
        }

        public Builder correocontacto(String correocontacto) {
            this.correocontacto = correocontacto;
            return this;
        }

        public Builder principal(boolean principal) {
            this.principal = principal;
            return this;
        }

        public Builder idcliente(UUID idcliente) {
            this.idcliente = idcliente;
            return this;
        }

        public SedeDomain build() {
            return new SedeDomain(this);
        }
    }
}
