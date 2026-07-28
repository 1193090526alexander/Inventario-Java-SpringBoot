package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Fase física del proceso de producción (Inoculación, Fermentación,
 * Cosecha, ...). {@code convencion} es el código corto que se usa al armar
 * el nombre del lote cuando la producción arranca.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "estadoprocesoproduccion",
        uniqueConstraints = @UniqueConstraint(name = "uk_estadoprocesoproduccion_empresa_convencion", columnNames = {"idempresa", "convencion"})
)
public class EstadoProcesoProduccionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 10)
    private String convencion;
    @Column(nullable = false, length = 150)
    private String significado;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
