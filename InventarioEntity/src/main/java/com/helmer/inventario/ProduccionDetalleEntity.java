package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Línea de una {@link ProduccionEntity}: cuánta cantidad de esa orden le
 * corresponde a una línea de pedido puntual ({@code detalle}). Cuando la
 * orden incluye cantidad "de relleno" (para completar el tamaño de lote sin
 * que haya suficiente demanda real todavía), {@code detalle} queda en null y
 * esa cantidad no tiene dueño hasta que se reserve más adelante.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "produccion_detalle")
public class ProduccionDetalleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idproducciondetalle;
    @ManyToOne
    @JoinColumn(name = "idop", nullable = false)
    private ProduccionEntity produccion;
    @ManyToOne
    @JoinColumn(name = "iddetalle")
    private DetallePedidoEntity detalle;
    @Column(nullable = false)
    private Integer cantidad;

}
