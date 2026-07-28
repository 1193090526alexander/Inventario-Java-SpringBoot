package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * idmetodoproduccion es un id de negocio ("L0", "L1", ... ver
 * RegistrarMetodoProduccionUseCaseImpl), no lo genera la base de datos.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "metodoproduccion")
public class MetodoProduccionEntity {

    @Id
    @Column(length = 10)
    private String idmetodoproduccion;
    @Column(nullable = false, length = 100)
    private String nombre;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
