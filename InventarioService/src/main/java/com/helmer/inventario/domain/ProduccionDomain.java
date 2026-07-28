package com.helmer.inventario.domain;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ProduccionDomain {

    private final String idop;
    private final String lote;
    private final CepaDomain cepa;
    private final String idpedido;
    private final UUID idcliente;
    private final EstadoProduccionDomain estadoProduccion;
    private final UUID idprofesional;
    private final Date fechainicioproceso;
    private final Date fechafinproceso;
    private final MetodoProduccionDomain metodoProduccion;
    private final EstadoProcesoProduccionDomain estadoProcesoProduccion;
    private final boolean enviadoACalidad;
    private final Date fechaEnvioCalidad;
    private final Date fechavencimiento;
    private final List<DemandaDetalleDomain> detalles;
    private final List<CalidadDomain> calidades;

    private ProduccionDomain(Builder builder) {
        this.idop = builder.idop;
        this.lote = builder.lote;
        this.cepa = builder.cepa;
        this.idpedido = builder.idpedido;
        this.idcliente = builder.idcliente;
        this.estadoProduccion = builder.estadoProduccion;
        this.idprofesional = builder.idprofesional;
        this.fechainicioproceso = builder.fechainicioproceso;
        this.fechafinproceso = builder.fechafinproceso;
        this.metodoProduccion = builder.metodoProduccion;
        this.estadoProcesoProduccion = builder.estadoProcesoProduccion;
        this.enviadoACalidad = builder.enviadoACalidad;
        this.fechaEnvioCalidad = builder.fechaEnvioCalidad;
        this.fechavencimiento = builder.fechavencimiento;
        this.detalles = builder.detalles;
        this.calidades = builder.calidades;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getIdop() {
        return idop;
    }

    public String getLote() {
        return lote;
    }

    public CepaDomain getCepa() {
        return cepa;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public EstadoProduccionDomain getEstadoProduccion() {
        return estadoProduccion;
    }

    public UUID getIdprofesional() {
        return idprofesional;
    }

    public Date getFechainicioproceso() {
        return fechainicioproceso;
    }

    public Date getFechafinproceso() {
        return fechafinproceso;
    }

    public MetodoProduccionDomain getMetodoProduccion() {
        return metodoProduccion;
    }

    public EstadoProcesoProduccionDomain getEstadoProcesoProduccion() {
        return estadoProcesoProduccion;
    }

    public boolean isEnviadoACalidad() {
        return enviadoACalidad;
    }

    public Date getFechaEnvioCalidad() {
        return fechaEnvioCalidad;
    }

    public Date getFechavencimiento() {
        return fechavencimiento;
    }

    public List<DemandaDetalleDomain> getDetalles() {
        return detalles;
    }

    public List<CalidadDomain> getCalidades() {
        return calidades;
    }

    public static class Builder {
        private String idop;
        private String lote;
        private CepaDomain cepa;
        private String idpedido;
        private UUID idcliente;
        private EstadoProduccionDomain estadoProduccion;
        private UUID idprofesional;
        private Date fechainicioproceso;
        private Date fechafinproceso;
        private MetodoProduccionDomain metodoProduccion;
        private EstadoProcesoProduccionDomain estadoProcesoProduccion;
        private boolean enviadoACalidad;
        private Date fechaEnvioCalidad;
        private Date fechavencimiento;
        private List<DemandaDetalleDomain> detalles;
        private List<CalidadDomain> calidades;

        private Builder() {
        }

        public Builder idop(String idop) {
            this.idop = idop;
            return this;
        }

        public Builder lote(String lote) {
            this.lote = lote;
            return this;
        }

        public Builder cepa(CepaDomain cepa) {
            this.cepa = cepa;
            return this;
        }

        public Builder idpedido(String idpedido) {
            this.idpedido = idpedido;
            return this;
        }

        public Builder idcliente(UUID idcliente) {
            this.idcliente = idcliente;
            return this;
        }

        public Builder estadoProduccion(EstadoProduccionDomain estadoProduccion) {
            this.estadoProduccion = estadoProduccion;
            return this;
        }

        public Builder idprofesional(UUID idprofesional) {
            this.idprofesional = idprofesional;
            return this;
        }

        public Builder fechainicioproceso(Date fechainicioproceso) {
            this.fechainicioproceso = fechainicioproceso;
            return this;
        }

        public Builder fechafinproceso(Date fechafinproceso) {
            this.fechafinproceso = fechafinproceso;
            return this;
        }

        public Builder metodoProduccion(MetodoProduccionDomain metodoProduccion) {
            this.metodoProduccion = metodoProduccion;
            return this;
        }

        public Builder estadoProcesoProduccion(EstadoProcesoProduccionDomain estadoProcesoProduccion) {
            this.estadoProcesoProduccion = estadoProcesoProduccion;
            return this;
        }

        public Builder enviadoACalidad(boolean enviadoACalidad) {
            this.enviadoACalidad = enviadoACalidad;
            return this;
        }

        public Builder fechaEnvioCalidad(Date fechaEnvioCalidad) {
            this.fechaEnvioCalidad = fechaEnvioCalidad;
            return this;
        }

        public Builder fechavencimiento(Date fechavencimiento) {
            this.fechavencimiento = fechavencimiento;
            return this;
        }

        public Builder detalles(List<DemandaDetalleDomain> detalles) {
            this.detalles = detalles;
            return this;
        }

        public Builder calidades(List<CalidadDomain> calidades) {
            this.calidades = calidades;
            return this;
        }

        public ProduccionDomain build() {
            return new ProduccionDomain(this);
        }
    }
}
