package com.helmer.inventario.domain;

import java.util.List;

/**
 * Una fila de la pantalla de Demanda: cuánta cantidad está pendiente de
 * surtir para una cepa (suma de líneas de pedidos anticipados sin reservar
 * ni poolear en una producción) y qué stock disponible existe hoy para
 * cubrirla, así sea repartido en varios lotes.
 */
public class DemandaCepaDomain {

    private final CepaDomain cepa;
    private final int cantidadPendiente;
    private final List<DemandaDetalleDomain> pendientes;
    private final List<KardexDomain> disponible;

    private DemandaCepaDomain(Builder builder) {
        this.cepa = builder.cepa;
        this.cantidadPendiente = builder.cantidadPendiente;
        this.pendientes = builder.pendientes;
        this.disponible = builder.disponible;
    }

    public static Builder builder() {
        return new Builder();
    }

    public CepaDomain getCepa() {
        return cepa;
    }

    public int getCantidadPendiente() {
        return cantidadPendiente;
    }

    public List<KardexDomain> getDisponible() {
        return disponible;
    }

    public List<DemandaDetalleDomain> getPendientes() {
        return pendientes;
    }

    public static class Builder {
        private CepaDomain cepa;
        private int cantidadPendiente;
        private List<DemandaDetalleDomain> pendientes;
        private List<KardexDomain> disponible;

        private Builder() {
        }

        public Builder cepa(CepaDomain cepa) {
            this.cepa = cepa;
            return this;
        }

        public Builder cantidadPendiente(int cantidadPendiente) {
            this.cantidadPendiente = cantidadPendiente;
            return this;
        }

        public Builder disponible(List<KardexDomain> disponible) {
            this.disponible = disponible;
            return this;
        }

        public Builder pendientes(List<DemandaDetalleDomain> pendientes) {
            this.pendientes = pendientes;
            return this;
        }

        public DemandaCepaDomain build() {
            return new DemandaCepaDomain(this);
        }
    }
}
