package com.helmer.inventario.domain;

import java.util.Date;
import java.util.UUID;

public class CalidadDomain {

    private final UUID idcalidad;
    private final String idop;
    private final String lote;
    private final TipoAnalisisDomain tipoAnalisis;
    private final Double esporasml;
    private final Double ufcml;
    private final String dilucion;
    private final Integer ncolonias;
    private final Integer ncoloniasdilucion;
    private final Double pureza;
    private final String observacion;
    private final String usuarioanalisis;
    private final Date fecharegistro;
    private final String resultado;
    private final Date fechaevaluacion;

    private CalidadDomain(Builder builder) {
        this.idcalidad = builder.idcalidad;
        this.idop = builder.idop;
        this.lote = builder.lote;
        this.tipoAnalisis = builder.tipoAnalisis;
        this.esporasml = builder.esporasml;
        this.ufcml = builder.ufcml;
        this.dilucion = builder.dilucion;
        this.ncolonias = builder.ncolonias;
        this.ncoloniasdilucion = builder.ncoloniasdilucion;
        this.pureza = builder.pureza;
        this.observacion = builder.observacion;
        this.usuarioanalisis = builder.usuarioanalisis;
        this.fecharegistro = builder.fecharegistro;
        this.resultado = builder.resultado;
        this.fechaevaluacion = builder.fechaevaluacion;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdcalidad() {
        return idcalidad;
    }

    public String getIdop() {
        return idop;
    }

    public String getLote() {
        return lote;
    }

    public TipoAnalisisDomain getTipoAnalisis() {
        return tipoAnalisis;
    }

    public Double getEsporasml() {
        return esporasml;
    }

    public Double getUfcml() {
        return ufcml;
    }

    public String getDilucion() {
        return dilucion;
    }

    public Integer getNcolonias() {
        return ncolonias;
    }

    public Integer getNcoloniasdilucion() {
        return ncoloniasdilucion;
    }

    public Double getPureza() {
        return pureza;
    }

    public String getObservacion() {
        return observacion;
    }

    public String getUsuarioanalisis() {
        return usuarioanalisis;
    }

    public Date getFecharegistro() {
        return fecharegistro;
    }

    public String getResultado() {
        return resultado;
    }

    public Date getFechaevaluacion() {
        return fechaevaluacion;
    }

    public static class Builder {
        private UUID idcalidad;
        private String idop;
        private String lote;
        private TipoAnalisisDomain tipoAnalisis;
        private Double esporasml;
        private Double ufcml;
        private String dilucion;
        private Integer ncolonias;
        private Integer ncoloniasdilucion;
        private Double pureza;
        private String observacion;
        private String usuarioanalisis;
        private Date fecharegistro;
        private String resultado;
        private Date fechaevaluacion;

        private Builder() {
        }

        public Builder idcalidad(UUID idcalidad) {
            this.idcalidad = idcalidad;
            return this;
        }

        public Builder idop(String idop) {
            this.idop = idop;
            return this;
        }

        public Builder lote(String lote) {
            this.lote = lote;
            return this;
        }

        public Builder tipoAnalisis(TipoAnalisisDomain tipoAnalisis) {
            this.tipoAnalisis = tipoAnalisis;
            return this;
        }

        public Builder esporasml(Double esporasml) {
            this.esporasml = esporasml;
            return this;
        }

        public Builder ufcml(Double ufcml) {
            this.ufcml = ufcml;
            return this;
        }

        public Builder dilucion(String dilucion) {
            this.dilucion = dilucion;
            return this;
        }

        public Builder ncolonias(Integer ncolonias) {
            this.ncolonias = ncolonias;
            return this;
        }

        public Builder ncoloniasdilucion(Integer ncoloniasdilucion) {
            this.ncoloniasdilucion = ncoloniasdilucion;
            return this;
        }

        public Builder pureza(Double pureza) {
            this.pureza = pureza;
            return this;
        }

        public Builder observacion(String observacion) {
            this.observacion = observacion;
            return this;
        }

        public Builder usuarioanalisis(String usuarioanalisis) {
            this.usuarioanalisis = usuarioanalisis;
            return this;
        }

        public Builder fecharegistro(Date fecharegistro) {
            this.fecharegistro = fecharegistro;
            return this;
        }

        public Builder resultado(String resultado) {
            this.resultado = resultado;
            return this;
        }

        public Builder fechaevaluacion(Date fechaevaluacion) {
            this.fechaevaluacion = fechaevaluacion;
            return this;
        }

        public CalidadDomain build() {
            return new CalidadDomain(this);
        }
    }
}
