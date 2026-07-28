package com.helmer.inventario;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ProduccionDTO {

    private String idop;
    private String lote;
    private CepaDTO cepa;
    private String idpedido;
    private UUID idcliente;
    private EstadoProduccionDTO estadoProduccion;
    private UUID idprofesional;
    private Date fechainicioproceso;
    private Date fechafinproceso;
    private MetodoProduccionDTO metodoProduccion;
    private EstadoProcesoProduccionDTO estadoProcesoProduccion;
    private boolean enviadoACalidad;
    private Date fechaEnvioCalidad;
    private Date fechavencimiento;
    private List<DemandaDetalleDTO> detalles;
    private List<CalidadDTO> calidades;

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

    public CepaDTO getCepa() {
        return cepa;
    }

    public void setCepa(CepaDTO cepa) {
        this.cepa = cepa;
    }

    public String getIdpedido() {
        return idpedido;
    }

    public void setIdpedido(String idpedido) {
        this.idpedido = idpedido;
    }

    public UUID getIdcliente() {
        return idcliente;
    }

    public void setIdcliente(UUID idcliente) {
        this.idcliente = idcliente;
    }

    public EstadoProduccionDTO getEstadoProduccion() {
        return estadoProduccion;
    }

    public void setEstadoProduccion(EstadoProduccionDTO estadoProduccion) {
        this.estadoProduccion = estadoProduccion;
    }

    public UUID getIdprofesional() {
        return idprofesional;
    }

    public void setIdprofesional(UUID idprofesional) {
        this.idprofesional = idprofesional;
    }

    public Date getFechainicioproceso() {
        return fechainicioproceso;
    }

    public void setFechainicioproceso(Date fechainicioproceso) {
        this.fechainicioproceso = fechainicioproceso;
    }

    public Date getFechafinproceso() {
        return fechafinproceso;
    }

    public void setFechafinproceso(Date fechafinproceso) {
        this.fechafinproceso = fechafinproceso;
    }

    public MetodoProduccionDTO getMetodoProduccion() {
        return metodoProduccion;
    }

    public void setMetodoProduccion(MetodoProduccionDTO metodoProduccion) {
        this.metodoProduccion = metodoProduccion;
    }

    public EstadoProcesoProduccionDTO getEstadoProcesoProduccion() {
        return estadoProcesoProduccion;
    }

    public void setEstadoProcesoProduccion(EstadoProcesoProduccionDTO estadoProcesoProduccion) {
        this.estadoProcesoProduccion = estadoProcesoProduccion;
    }

    public boolean isEnviadoACalidad() {
        return enviadoACalidad;
    }

    public void setEnviadoACalidad(boolean enviadoACalidad) {
        this.enviadoACalidad = enviadoACalidad;
    }

    public Date getFechaEnvioCalidad() {
        return fechaEnvioCalidad;
    }

    public void setFechaEnvioCalidad(Date fechaEnvioCalidad) {
        this.fechaEnvioCalidad = fechaEnvioCalidad;
    }

    public Date getFechavencimiento() {
        return fechavencimiento;
    }

    public void setFechavencimiento(Date fechavencimiento) {
        this.fechavencimiento = fechavencimiento;
    }

    public List<DemandaDetalleDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DemandaDetalleDTO> detalles) {
        this.detalles = detalles;
    }

    public List<CalidadDTO> getCalidades() {
        return calidades;
    }

    public void setCalidades(List<CalidadDTO> calidades) {
        this.calidades = calidades;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ProduccionDTO dto = new ProduccionDTO();

        private Builder() {
        }

        public Builder idop(String idop) {
            dto.setIdop(idop);
            return this;
        }

        public Builder lote(String lote) {
            dto.setLote(lote);
            return this;
        }

        public Builder cepa(CepaDTO cepa) {
            dto.setCepa(cepa);
            return this;
        }

        public Builder idpedido(String idpedido) {
            dto.setIdpedido(idpedido);
            return this;
        }

        public Builder idcliente(UUID idcliente) {
            dto.setIdcliente(idcliente);
            return this;
        }

        public Builder estadoProduccion(EstadoProduccionDTO estadoProduccion) {
            dto.setEstadoProduccion(estadoProduccion);
            return this;
        }

        public Builder idprofesional(UUID idprofesional) {
            dto.setIdprofesional(idprofesional);
            return this;
        }

        public Builder fechainicioproceso(Date fechainicioproceso) {
            dto.setFechainicioproceso(fechainicioproceso);
            return this;
        }

        public Builder fechafinproceso(Date fechafinproceso) {
            dto.setFechafinproceso(fechafinproceso);
            return this;
        }

        public Builder metodoProduccion(MetodoProduccionDTO metodoProduccion) {
            dto.setMetodoProduccion(metodoProduccion);
            return this;
        }

        public Builder estadoProcesoProduccion(EstadoProcesoProduccionDTO estadoProcesoProduccion) {
            dto.setEstadoProcesoProduccion(estadoProcesoProduccion);
            return this;
        }

        public Builder enviadoACalidad(boolean enviadoACalidad) {
            dto.setEnviadoACalidad(enviadoACalidad);
            return this;
        }

        public Builder fechaEnvioCalidad(Date fechaEnvioCalidad) {
            dto.setFechaEnvioCalidad(fechaEnvioCalidad);
            return this;
        }

        public Builder fechavencimiento(Date fechavencimiento) {
            dto.setFechavencimiento(fechavencimiento);
            return this;
        }

        public Builder detalles(List<DemandaDetalleDTO> detalles) {
            dto.setDetalles(detalles);
            return this;
        }

        public Builder calidades(List<CalidadDTO> calidades) {
            dto.setCalidades(calidades);
            return this;
        }

        public ProduccionDTO build() {
            return dto;
        }
    }
}
