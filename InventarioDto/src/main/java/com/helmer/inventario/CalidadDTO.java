package com.helmer.inventario;

import java.util.Date;
import java.util.UUID;

public class CalidadDTO {

    private UUID idcalidad;
    private String idop;
    private String lote;
    private TipoAnalisisDTO tipoAnalisis;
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

    public UUID getIdcalidad() {
        return idcalidad;
    }

    public void setIdcalidad(UUID idcalidad) {
        this.idcalidad = idcalidad;
    }

    public String getIdop() {
        return idop;
    }

    public void setIdop(String idop) {
        this.idop = idop;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public TipoAnalisisDTO getTipoAnalisis() {
        return tipoAnalisis;
    }

    public void setTipoAnalisis(TipoAnalisisDTO tipoAnalisis) {
        this.tipoAnalisis = tipoAnalisis;
    }

    public Double getEsporasml() {
        return esporasml;
    }

    public void setEsporasml(Double esporasml) {
        this.esporasml = esporasml;
    }

    public Double getUfcml() {
        return ufcml;
    }

    public void setUfcml(Double ufcml) {
        this.ufcml = ufcml;
    }

    public String getDilucion() {
        return dilucion;
    }

    public void setDilucion(String dilucion) {
        this.dilucion = dilucion;
    }

    public Integer getNcolonias() {
        return ncolonias;
    }

    public void setNcolonias(Integer ncolonias) {
        this.ncolonias = ncolonias;
    }

    public Integer getNcoloniasdilucion() {
        return ncoloniasdilucion;
    }

    public void setNcoloniasdilucion(Integer ncoloniasdilucion) {
        this.ncoloniasdilucion = ncoloniasdilucion;
    }

    public Double getPureza() {
        return pureza;
    }

    public void setPureza(Double pureza) {
        this.pureza = pureza;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getUsuarioanalisis() {
        return usuarioanalisis;
    }

    public void setUsuarioanalisis(String usuarioanalisis) {
        this.usuarioanalisis = usuarioanalisis;
    }

    public Date getFecharegistro() {
        return fecharegistro;
    }

    public void setFecharegistro(Date fecharegistro) {
        this.fecharegistro = fecharegistro;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public Date getFechaevaluacion() {
        return fechaevaluacion;
    }

    public void setFechaevaluacion(Date fechaevaluacion) {
        this.fechaevaluacion = fechaevaluacion;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final CalidadDTO dto = new CalidadDTO();

        private Builder() {
        }

        public Builder idcalidad(UUID idcalidad) {
            dto.setIdcalidad(idcalidad);
            return this;
        }

        public Builder idop(String idop) {
            dto.setIdop(idop);
            return this;
        }

        public Builder lote(String lote) {
            dto.setLote(lote);
            return this;
        }

        public Builder tipoAnalisis(TipoAnalisisDTO tipoAnalisis) {
            dto.setTipoAnalisis(tipoAnalisis);
            return this;
        }

        public Builder esporasml(Double esporasml) {
            dto.setEsporasml(esporasml);
            return this;
        }

        public Builder ufcml(Double ufcml) {
            dto.setUfcml(ufcml);
            return this;
        }

        public Builder dilucion(String dilucion) {
            dto.setDilucion(dilucion);
            return this;
        }

        public Builder ncolonias(Integer ncolonias) {
            dto.setNcolonias(ncolonias);
            return this;
        }

        public Builder ncoloniasdilucion(Integer ncoloniasdilucion) {
            dto.setNcoloniasdilucion(ncoloniasdilucion);
            return this;
        }

        public Builder pureza(Double pureza) {
            dto.setPureza(pureza);
            return this;
        }

        public Builder observacion(String observacion) {
            dto.setObservacion(observacion);
            return this;
        }

        public Builder usuarioanalisis(String usuarioanalisis) {
            dto.setUsuarioanalisis(usuarioanalisis);
            return this;
        }

        public Builder fecharegistro(Date fecharegistro) {
            dto.setFecharegistro(fecharegistro);
            return this;
        }

        public Builder resultado(String resultado) {
            dto.setResultado(resultado);
            return this;
        }

        public Builder fechaevaluacion(Date fechaevaluacion) {
            dto.setFechaevaluacion(fechaevaluacion);
            return this;
        }

        public CalidadDTO build() {
            return dto;
        }
    }
}
