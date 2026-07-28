package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@IdClass(CepaId.class)
@Table(name = "cepa")
public class CepaEntity {

    @Id
    private UUID idempresa;
    @Id
    @Column(length = 10)
    private String idcepa;
    @JoinColumn(name = "idespecie", nullable = false)
    @ManyToOne
    private EspecieEntity especie;
    @Column(nullable = false, length = 150)
    private String blancobiologico;
    @Column(nullable = false)
    private boolean estado;
    /** Navegación de solo lectura hacia la misma columna "idempresa" del @Id
     * (no se puede volver a escribir por esta relación, ver CepaId). */
    @ManyToOne
    @JoinColumn(name = "idempresa", insertable = false, updatable = false)
    private EmpresaEntity empresa;

}
