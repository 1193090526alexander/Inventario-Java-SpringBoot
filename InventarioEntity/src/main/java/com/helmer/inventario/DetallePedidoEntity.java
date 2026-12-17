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
        name = "detallepedido",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_detallepedido_pedido_cepa",
                columnNames = {"idpedido", "idcepa"}
        )
)
public class DetallePedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID iddetalle;
    @ManyToOne
    @JoinColumn(name = "idpedido", nullable = false)
    private PedidoEntity pedido;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
    /** Escribe la columna "idcepa". */
    @Column(name = "idcepa", nullable = false, length = 10)
    private String idcepa;
    /** FK compuesta hacia CepaEntity (llave primaria idempresa+idcepa, ver
     * CepaId) — ambas columnas las escriben `empresa` e `idcepa` de arriba
     * (mismas columnas), esta relación queda solo de lectura. */
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "idempresa", referencedColumnName = "idempresa", insertable = false, updatable = false),
            @JoinColumn(name = "idcepa", referencedColumnName = "idcepa", insertable = false, updatable = false)
    })
    private CepaEntity cepa;
    @Column(nullable = false)
    private Integer cantidad;
    /** Estado propio de esta línea a lo largo de todo el flujo (demanda,
     * producción, calidad, despacho) — reusa el mismo catálogo que
     * PedidoEntity.estadoPedido, que ahora se calcula a partir de estos
     * (ver RecalculadorEstadoPedido) en vez de asignarse a mano. */
    @ManyToOne
    @JoinColumn(name = "idestadodetallepedido", nullable = false)
    private EstadoPedidoEntity estadoDetallePedido;

}
