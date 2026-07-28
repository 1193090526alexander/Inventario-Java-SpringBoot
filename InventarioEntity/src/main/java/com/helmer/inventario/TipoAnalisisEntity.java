package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Catálogo de tipos de análisis de calidad (ej. "Conteo de esporas",
 * "Pureza microbiológica"), elegido al registrar cada análisis de un lote.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "tipoanalisis",
        uniqueConstraints = @UniqueConstraint(name = "uk_tipoanalisis_empresa_nombre", columnNames = {"idempresa", "nombre"})
)
public class TipoAnalisisEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idtipoanalisis;
    @Column(nullable = false, length = 150)
    private String nombre;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
