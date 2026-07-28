package com.helmer.inventario.domain;

import java.util.List;
import java.util.UUID;

public class EmpresaTransportadoraDomain {

    private final UUID idempresatransportadora;
    private final String nombre;
    private final String nit;
    private final String telefono;
    private final String correo;
    private final boolean activa;
    private final List<SedeTransportadoraDomain> sedes;

    private EmpresaTransportadoraDomain(Builder builder) {
        this.idempresatransportadora = builder.idempresatransportadora;
        this.nombre = builder.nombre;
        this.nit = builder.nit;
        this.telefono = builder.telefono;
        this.correo = builder.correo;
        this.activa = builder.activa;
        this.sedes = builder.sedes == null ? List.of() : List.copyOf(builder.sedes);
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdempresatransportadora() {
        return idempresatransportadora;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNit() {
        return nit;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public boolean isActiva() {
        return activa;
    }

    public List<SedeTransportadoraDomain> getSedes() {
        return sedes;
    }

    public static class Builder {
        private UUID idempresatransportadora;
        private String nombre;
        private String nit;
        private String telefono;
        private String correo;
        private boolean activa = true;
        private List<SedeTransportadoraDomain> sedes;

        private Builder() {
        }

        public Builder idempresatransportadora(UUID v) {
            this.idempresatransportadora = v;
            return this;
        }

        public Builder nombre(String v) {
            this.nombre = v;
            return this;
        }

        public Builder nit(String v) {
            this.nit = v;
            return this;
        }

        public Builder telefono(String v) {
            this.telefono = v;
            return this;
        }

        public Builder correo(String v) {
            this.correo = v;
            return this;
        }

        public Builder activa(boolean v) {
            this.activa = v;
            return this;
        }

        public Builder sedes(List<SedeTransportadoraDomain> v) {
            this.sedes = v;
            return this;
        }

        public EmpresaTransportadoraDomain build() {
            return new EmpresaTransportadoraDomain(this);
        }
    }
}
