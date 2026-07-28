package com.helmer.inventario;

import java.util.Date;
import java.util.List;

public class DespachoDTO {

    private String idespacho;
    private String idpedido;
    private String idcliente;
    private String nombreCliente;
    private String estado;
    private Date fechaestimada;
    private Date fechareal;
    private Integer cantidadtotalpendiente;
    private Integer cantidadtotalconfirmada;
    private String direccion;
    private String municipio;
    private String referencia;
    private String nombreContacto;
    private String telefonoContacto;
    private String idresponsable;
    private String idvalidador;
    private String idempresatransportadora;
    private String nombreEmpresaTransportadora;
    private String idsedetransportadora;
    private String nombreSedeTransportadora;
    private String domiciliarionombre;
    private String guiaenvio;
    private String observaciones;
    private Date fechacreacion;
    private String creadopor;
    private List<DetalleDespachoDTO> detalles;

    public String getIdespacho() {
        return idespacho;
    }

    public void setIdespacho(String idespacho) {
        this.idespacho = idespacho;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public void setIdpedido(String idpedido) {
        this.idpedido = idpedido;
    }

    public String getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(String idcliente) {
        this.idcliente = idcliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Date getFechaestimada() {
        return fechaestimada;
    }

    public void setFechaestimada(Date fechaestimada) {
        this.fechaestimada = fechaestimada;
    }

    public Date getFechareal() {
        return fechareal;
    }

    public void setFechareal(Date fechareal) {
        this.fechareal = fechareal;
    }

    public Integer getCantidadtotalpendiente() {
        return cantidadtotalpendiente;
    }

    public void setCantidadtotalpendiente(Integer cantidadtotalpendiente) {
        this.cantidadtotalpendiente = cantidadtotalpendiente;
    }

    public Integer getCantidadtotalconfirmada() {
        return cantidadtotalconfirmada;
    }

    public void setCantidadtotalconfirmada(Integer cantidadtotalconfirmada) {
        this.cantidadtotalconfirmada = cantidadtotalconfirmada;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getNombreContacto() {
        return nombreContacto;
    }

    public void setNombreContacto(String nombreContacto) {
        this.nombreContacto = nombreContacto;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

    public String getIdresponsable() {
        return idresponsable;
    }

    public void setIdresponsable(String idresponsable) {
        this.idresponsable = idresponsable;
    }

    public String getIdvalidador() {
        return idvalidador;
    }

    public void setIdvalidador(String idvalidador) {
        this.idvalidador = idvalidador;
    }

    public String getIdempresatransportadora() {
        return idempresatransportadora;
    }

    public void setIdempresatransportadora(String idempresatransportadora) {
        this.idempresatransportadora = idempresatransportadora;
    }

    public String getNombreEmpresaTransportadora() {
        return nombreEmpresaTransportadora;
    }

    public void setNombreEmpresaTransportadora(String nombreEmpresaTransportadora) {
        this.nombreEmpresaTransportadora = nombreEmpresaTransportadora;
    }

    public String getIdsedetransportadora() {
        return idsedetransportadora;
    }

    public void setIdsedetransportadora(String idsedetransportadora) {
        this.idsedetransportadora = idsedetransportadora;
    }

    public String getNombreSedeTransportadora() {
        return nombreSedeTransportadora;
    }

    public void setNombreSedeTransportadora(String nombreSedeTransportadora) {
        this.nombreSedeTransportadora = nombreSedeTransportadora;
    }

    public String getDomiciliarionombre() {
        return domiciliarionombre;
    }

    public void setDomiciliarionombre(String domiciliarionombre) {
        this.domiciliarionombre = domiciliarionombre;
    }

    public String getGuiaenvio() {
        return guiaenvio;
    }

    public void setGuiaenvio(String guiaenvio) {
        this.guiaenvio = guiaenvio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Date getFechacreacion() {
        return fechacreacion;
    }

    public void setFechacreacion(Date fechacreacion) {
        this.fechacreacion = fechacreacion;
    }

    public String getCreadopor() {
        return creadopor;
    }

    public void setCreadopor(String creadopor) {
        this.creadopor = creadopor;
    }

    public List<DetalleDespachoDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleDespachoDTO> detalles) {
        this.detalles = detalles;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final DespachoDTO dto = new DespachoDTO();

        private Builder() {
        }

        public Builder idespacho(String v) {
            dto.setIdespacho(v);
            return this;
        }

        public Builder idpedido(String v) {
            dto.setIdpedido(v);
            return this;
        }

        public Builder idcliente(String v) {
            dto.setIdcliente(v);
            return this;
        }

        public Builder nombreCliente(String v) {
            dto.setNombreCliente(v);
            return this;
        }

        public Builder estado(String v) {
            dto.setEstado(v);
            return this;
        }

        public Builder fechaestimada(Date v) {
            dto.setFechaestimada(v);
            return this;
        }

        public Builder fechareal(Date v) {
            dto.setFechareal(v);
            return this;
        }

        public Builder cantidadtotalpendiente(Integer v) {
            dto.setCantidadtotalpendiente(v);
            return this;
        }

        public Builder cantidadtotalconfirmada(Integer v) {
            dto.setCantidadtotalconfirmada(v);
            return this;
        }

        public Builder direccion(String v) {
            dto.setDireccion(v);
            return this;
        }

        public Builder municipio(String v) {
            dto.setMunicipio(v);
            return this;
        }

        public Builder referencia(String v) {
            dto.setReferencia(v);
            return this;
        }

        public Builder nombreContacto(String v) {
            dto.setNombreContacto(v);
            return this;
        }

        public Builder telefonoContacto(String v) {
            dto.setTelefonoContacto(v);
            return this;
        }

        public Builder idresponsable(String v) {
            dto.setIdresponsable(v);
            return this;
        }

        public Builder idvalidador(String v) {
            dto.setIdvalidador(v);
            return this;
        }

        public Builder idempresatransportadora(String v) {
            dto.setIdempresatransportadora(v);
            return this;
        }

        public Builder nombreEmpresaTransportadora(String v) {
            dto.setNombreEmpresaTransportadora(v);
            return this;
        }

        public Builder idsedetransportadora(String v) {
            dto.setIdsedetransportadora(v);
            return this;
        }

        public Builder nombreSedeTransportadora(String v) {
            dto.setNombreSedeTransportadora(v);
            return this;
        }

        public Builder domiciliarionombre(String v) {
            dto.setDomiciliarionombre(v);
            return this;
        }

        public Builder guiaenvio(String v) {
            dto.setGuiaenvio(v);
            return this;
        }

        public Builder observaciones(String v) {
            dto.setObservaciones(v);
            return this;
        }

        public Builder fechacreacion(Date v) {
            dto.setFechacreacion(v);
            return this;
        }

        public Builder creadopor(String v) {
            dto.setCreadopor(v);
            return this;
        }

        public Builder detalles(List<DetalleDespachoDTO> v) {
            dto.setDetalles(v);
            return this;
        }

        public DespachoDTO build() {
            return dto;
        }
    }
}
