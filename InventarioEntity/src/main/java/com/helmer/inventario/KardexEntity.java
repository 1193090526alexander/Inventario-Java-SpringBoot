package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.UUID;

/**
 * Ledger de inventario: cada fila es una porción de un lote producido
 * ({@link ProduccionEntity}), reservada o no a una línea de pedido puntual
 * ({@code detalle}, nullable). {@code lote} se copia una sola vez desde la
 * producción que la originó (todas las filas de un mismo OP comparten
 * físicamente el mismo lote); la cepa no se repite aquí, se llega a ella vía
 * {@code produccion.cepa}.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "kardex")
public class KardexEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idkardex;
    @Column(nullable = false, length = 40)
    private String lote;
    @ManyToOne
    @JoinColumn(name = "idop", nullable = false)
    private ProduccionEntity produccion;
    @ManyToOne
    @JoinColumn(name = "iddetalle")
    private DetallePedidoEntity detalle;
    @Column(nullable = false)
    private Integer cantidad;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipokardex", nullable = false, length = 20)
    private TipoKardex tipoKardex;
    @Column(nullable = false)
    private Date fechavencimiento;
    private Date fechamaximadespacho;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
