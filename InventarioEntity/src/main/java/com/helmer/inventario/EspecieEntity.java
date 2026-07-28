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
        name = "especie",
        uniqueConstraints = @UniqueConstraint(name = "uk_especie_empresa_nombre", columnNames = {"idempresa", "nombre"})
)
public class EspecieEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idespecie;
    @Column(nullable = false, length = 100)
    private String nombre;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
