package com.helmer.inventario.domain;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public class DespachoDomain {

    private final String idespacho;
    private final String idpedido;
    private final String idcliente;
    private final String nombreCliente;
    private final String estado;
    private final Date fechaestimada;
    private final Date fechareal;
    private final Integer cantidadtotalpendiente;
    private final Integer cantidadtotalconfirmada;
    private final DireccionEnvioDomain direccionEnvio;
    private final String idresponsable;
    private final String idvalidador;
    private final UUID idempresatransportadora;
    private final String nombreEmpresaTransportadora;
    private final UUID idsedetransportadora;
    private final String nombreSedeTransportadora;
    private final String domiciliarionombre;
    private final String guiaenvio;
    private final String observaciones;
    private final Date fechacreacion;
    private final String creadopor;
    private final UUID idempresa;
    private final List<DetalleDespachoDomain> detalles;

    private DespachoDomain(Builder builder) {
        this.idespacho = builder.idespacho;
        this.idpedido = builder.idpedido;
        this.idcliente = builder.idcliente;
        this.nombreCliente = builder.nombreCliente;
        this.estado = builder.estado;
        this.fechaestimada = builder.fechaestimada;
        this.fechareal = builder.fechareal;
        this.cantidadtotalpendiente = builder.cantidadtotalpendiente;
        this.cantidadtotalconfirmada = builder.cantidadtotalconfirmada;
        this.direccionEnvio = builder.direccionEnvio;
        this.idresponsable = builder.idresponsable;
        this.idvalidador = builder.idvalidador;
        this.idempresatransportadora = builder.idempresatransportadora;
        this.nombreEmpresaTransportadora = builder.nombreEmpresaTransportadora;
        this.idsedetransportadora = builder.idsedetransportadora;
        this.nombreSedeTransportadora = builder.nombreSedeTransportadora;
        this.domiciliarionombre = builder.domiciliarionombre;
        this.guiaenvio = builder.guiaenvio;
        this.observaciones = builder.observaciones;
        this.fechacreacion = builder.fechacreacion;
        this.creadopor = builder.creadopor;
        this.idempresa = builder.idempresa;
        this.detalles = builder.detalles == null ? List.of() : List.copyOf(builder.detalles);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getIdespacho() {
        return idespacho;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public String getIdcliente() {
        return idcliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getEstado() {
        return estado;
    }

    public Date getFechaestimada() {
        return fechaestimada;
    }

    public Date getFechareal() {
        return fechareal;
    }

    public Integer getCantidadtotalpendiente() {
        return cantidadtotalpendiente;
    }

    public Integer getCantidadtotalconfirmada() {
        return cantidadtotalconfirmada;
    }

    public DireccionEnvioDomain getDireccionEnvio() {
        return direccionEnvio;
    }

    public String getIdresponsable() {
        return idresponsable;
    }

    public String getIdvalidador() {
        return idvalidador;
    }

    public UUID getIdempresatransportadora() {
        return idempresatransportadora;
    }

    public String getNombreEmpresaTransportadora() {
        return nombreEmpresaTransportadora;
    }

    public UUID getIdsedetransportadora() {
        return idsedetransportadora;
    }

    public String getNombreSedeTransportadora() {
        return nombreSedeTransportadora;
    }

    public String getDomiciliarionombre() {
        return domiciliarionombre;
    }

    public String getGuiaenvio() {
        return guiaenvio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public Date getFechacreacion() {
        return fechacreacion;
    }

    public String getCreadopor() {
        return creadopor;
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public List<DetalleDespachoDomain> getDetalles() {
        return detalles;
    }

    public static class Builder {
        private String idespacho;
        private String idpedido;
        private String idcliente;
        private String nombreCliente;
        private String estado;
        private Date fechaestimada;
        private Date fechareal;
        private Integer cantidadtotalpendiente;
        private Integer cantidadtotalconfirmada;
        private DireccionEnvioDomain direccionEnvio;
        private String idresponsable;
        private String idvalidador;
        private UUID idempresatransportadora;
        private String nombreEmpresaTransportadora;
        private UUID idsedetransportadora;
        private String nombreSedeTransportadora;
        private String domiciliarionombre;
        private String guiaenvio;
        private String observaciones;
        private Date fechacreacion;
        private String creadopor;
        private UUID idempresa;
        private List<DetalleDespachoDomain> detalles;

        private Builder() {
        }

        public Builder idespacho(String v) {
            this.idespacho = v;
            return this;
        }

        public Builder idpedido(String v) {
            this.idpedido = v;
            return this;
        }

        public Builder idcliente(String v) {
            this.idcliente = v;
            return this;
        }

        public Builder nombreCliente(String v) {
            this.nombreCliente = v;
            return this;
        }

        public Builder estado(String v) {
            this.estado = v;
            return this;
        }

        public Builder fechaestimada(Date v) {
            this.fechaestimada = v;
            return this;
        }

        public Builder fechareal(Date v) {
            this.fechareal = v;
            return this;
        }

        public Builder cantidadtotalpendiente(Integer v) {
            this.cantidadtotalpendiente = v;
            return this;
        }

        public Builder cantidadtotalconfirmada(Integer v) {
            this.cantidadtotalconfirmada = v;
            return this;
        }

        public Builder direccionEnvio(DireccionEnvioDomain v) {
            this.direccionEnvio = v;
            return this;
        }

        public Builder idresponsable(String v) {
            this.idresponsable = v;
            return this;
        }

        public Builder idvalidador(String v) {
            this.idvalidador = v;
            return this;
        }

        public Builder idempresatransportadora(UUID v) {
            this.idempresatransportadora = v;
            return this;
        }

        public Builder nombreEmpresaTransportadora(String v) {
            this.nombreEmpresaTransportadora = v;
            return this;
        }

        public Builder idsedetransportadora(UUID v) {
            this.idsedetransportadora = v;
            return this;
        }

        public Builder nombreSedeTransportadora(String v) {
            this.nombreSedeTransportadora = v;
            return this;
        }

        public Builder domiciliarionombre(String v) {
            this.domiciliarionombre = v;
            return this;
        }

        public Builder guiaenvio(String v) {
            this.guiaenvio = v;
            return this;
        }

        public Builder observaciones(String v) {
            this.observaciones = v;
            return this;
        }

        public Builder fechacreacion(Date v) {
            this.fechacreacion = v;
            return this;
        }

        public Builder creadopor(String v) {
            this.creadopor = v;
            return this;
        }

        public Builder idempresa(UUID v) {
            this.idempresa = v;
            return this;
        }

        public Builder detalles(List<DetalleDespachoDomain> v) {
            this.detalles = v;
            return this;
        }

        public DespachoDomain build() {
            return new DespachoDomain(this);
        }
    }
}
