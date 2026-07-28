package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Relación N a N entre Cliente y Cepa: un cliente no puede tener la misma cepa
 * repetida (unique sobre idcliente+idcepa) y una cepa puede estar en 0 o muchas
 * de estas filas. Cuando una cepa se inactiva, todas sus filas aquí se eliminan
 * en la misma transacción (ver EstadoCepaUseCaseImpl), así que no se depende de
 * un ON DELETE CASCADE a nivel de base de datos.
 *
 * idempresa vive acá porque la llave primaria de CepaEntity ahora es
 * compuesta (idempresa, idcepa) — el FK hacia cepa tiene que referenciarla
 * completa. Debe coincidir siempre con la empresa del cliente Y la de la
 * cepa (se valida en la app, no a nivel de base de datos).
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "cepacliente",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_cepacliente_cliente_cepa",
                columnNames = {"idcliente", "idcepa"}
        )
)
public class CepaClienteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne
    @JoinColumn(name = "idcliente", nullable = false)
    private ClienteEntity cliente;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
    /** Escribe la columna "idcepa"; la relación {@code cepa} de abajo queda
     * de solo lectura para evitar el mismo mapeo de columna dos veces (ver
     * ProduccionEntity para el mismo patrón). */
    @Column(name = "idcepa", nullable = false, length = 10)
    private String idcepa;
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "idempresa", referencedColumnName = "idempresa", insertable = false, updatable = false),
            @JoinColumn(name = "idcepa", referencedColumnName = "idcepa", insertable = false, updatable = false)
    })
    private CepaEntity cepa;

}
