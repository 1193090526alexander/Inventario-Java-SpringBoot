package com.helmer.inventario;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Llave compuesta de CepaEntity: cada empresa reinicia su propio
 * consecutivo de cepas ("IH01, IH02, ..."), así que idcepa solo por sí
 * mismo ya no es único — dos empresas distintas pueden tener ambas una
 * cepa "IH01".
 */
public class CepaId implements Serializable {

    private UUID idempresa;
    private String idcepa;

    public CepaId() {
    }

    public CepaId(UUID idempresa, String idcepa) {
        this.idempresa = idempresa;
        this.idcepa = idcepa;
    }

    public UUID getIdempresa() {
        return idempresa;
    }

    public void setIdempresa(UUID idempresa) {
        this.idempresa = idempresa;
    }

    public String getIdcepa() {
        return idcepa;
    }

    public void setIdcepa(String idcepa) {
        this.idcepa = idcepa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CepaId cepaId)) return false;
        return Objects.equals(idempresa, cepaId.idempresa) && Objects.equals(idcepa, cepaId.idcepa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idempresa, idcepa);
    }
}
