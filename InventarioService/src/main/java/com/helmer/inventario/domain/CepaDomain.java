package com.helmer.inventario.domain;

import com.helmer.inventario.service.ServiceCustomException;

import java.util.UUID;

/**
 * Se construye siempre mediante {@link Builder}: al registrar una cepa nueva
 * idcepa llega nulo (el caso de uso le asigna el consecutivo IH01, IH02, ...) y
 * estado siempre nace en true; al reconstruir desde la base de datos ambos ya
 * vienen poblados con lo que haya persistido. Al ser inmutable, {@link #activar()}
 * e {@link #inactivar()} no modifican la instancia actual: devuelven una nueva
 * con el estado cambiado.
 */
public class CepaDomain {

    private final UUID idempresa;
    private final String idcepa;
    private final EspecieDomain especie;
    private final String blancobiologico;
    private final boolean estado;

    private CepaDomain(Builder builder) {
        this.idempresa = builder.idempresa;
        this.idcepa = builder.idcepa;
        this.especie = builder.especie;
        this.blancobiologico = builder.blancobiologico;
        this.estado = builder.estado;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public EspecieDomain getEspecie() {
        return especie;
    }

    public String getBlancobiologico() {
        return blancobiologico;
    }

    public boolean isEstado() {
        return estado;
    }

    public CepaDomain activar() {
        if (this.estado) {
            throw ServiceCustomException.createBusinessException(
                    "La cepa " + idcepa + " ya se encuentra activa",
                    "La cepa ya se encuentra activa"
            );
        }
        return builder()
                .idempresa(this.idempresa)
                .idcepa(this.idcepa)
                .especie(this.especie)
                .blancobiologico(this.blancobiologico)
                .estado(true)
                .build();
    }

    public CepaDomain inactivar() {
        if (!this.estado) {
            throw ServiceCustomException.createBusinessException(
                    "La cepa " + idcepa + " ya se encuentra inactiva",
                    "La cepa ya se encuentra inactiva"
            );
        }
        return builder()
                .idempresa(this.idempresa)
                .idcepa(this.idcepa)
                .especie(this.especie)
                .blancobiologico(this.blancobiologico)
                .estado(false)
                .build();
    }

    public static class Builder {
        private UUID idempresa;
        private String idcepa;
        private EspecieDomain especie;
        private String blancobiologico;
        private boolean estado;

        private Builder() {
        }

        public Builder idempresa(UUID idempresa) {
            this.idempresa = idempresa;
            return this;
        }

        public Builder idcepa(String idcepa) {
            this.idcepa = idcepa;
            return this;
        }

        public Builder especie(EspecieDomain especie) {
            this.especie = especie;
            return this;
        }

        public Builder blancobiologico(String blancobiologico) {
            this.blancobiologico = blancobiologico;
            return this;
        }

        public Builder estado(boolean estado) {
            this.estado = estado;
            return this;
        }

        public CepaDomain build() {
            return new CepaDomain(this);
        }
    }
}
