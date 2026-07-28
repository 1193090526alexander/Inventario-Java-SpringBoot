package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Un módulo (grupo del menú, ver NAV_GROUPS en el frontend) habilitado para
 * una empresa. La fila presente = habilitado; ausente = deshabilitado.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "empresa_modulo",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_empresa_modulo_empresa_modulo",
                columnNames = {"idempresa", "modulo"}
        )
)
public class EmpresaModuloEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
    private String modulo;
}
