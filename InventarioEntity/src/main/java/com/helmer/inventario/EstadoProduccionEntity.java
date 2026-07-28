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
@Table(
        name = "estadoproduccion",
        uniqueConstraints = @UniqueConstraint(name = "uk_estadoproduccion_empresa_nombre", columnNames = {"idempresa", "nombre"})
)
public class EstadoProduccionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idestadoproduccion;
    @Column(nullable = false, length = 50)
    private String nombre;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
