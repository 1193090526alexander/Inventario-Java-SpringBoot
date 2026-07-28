package com.helmer.inventario;

import java.util.List;

public class DemandaCepaDTO {

    private CepaDTO cepa;
    private int cantidadPendiente;
    private List<DemandaDetalleDTO> pendientes;
    private List<KardexDTO> disponible;

    public CepaDTO getCepa() {
        return cepa;
    }

    public void setCepa(CepaDTO cepa) {
        this.cepa = cepa;
    }

    public int getCantidadPendiente() {
        return cantidadPendiente;
    }

    public void setCantidadPendiente(int cantidadPendiente) {
        this.cantidadPendiente = cantidadPendiente;
    }

    public List<KardexDTO> getDisponible() {
        return disponible;
    }

    public void setDisponible(List<KardexDTO> disponible) {
        this.disponible = disponible;
    }

    public List<DemandaDetalleDTO> getPendientes() {
        return pendientes;
    }

    public void setPendientes(List<DemandaDetalleDTO> pendientes) {
        this.pendientes = pendientes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final DemandaCepaDTO dto = new DemandaCepaDTO();

        private Builder() {
        }

        public Builder cepa(CepaDTO cepa) {
            dto.setCepa(cepa);
            return this;
        }

        public Builder cantidadPendiente(int cantidadPendiente) {
            dto.setCantidadPendiente(cantidadPendiente);
            return this;
        }

        public Builder disponible(List<KardexDTO> disponible) {
            dto.setDisponible(disponible);
            return this;
        }

        public Builder pendientes(List<DemandaDetalleDTO> pendientes) {
            dto.setPendientes(pendientes);
            return this;
        }

        public DemandaCepaDTO build() {
            return dto;
        }
    }
}
