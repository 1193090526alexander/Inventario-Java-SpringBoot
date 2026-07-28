package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Una orden de producción (OP) agrupa hasta el tope de "litros por lote"
 * configurado por la empresa (ver ConfiguracionEmpresaEntity#litrosporlote)
 * unidades de una misma cepa, tomadas de una o varias líneas de pedido (ver
 * {@link ProduccionDetalleEntity}, que es donde vive la trazabilidad real
 * pedido-a-pedido). {@code pedido}/{@code cliente} solo quedan poblados cuando
 * toda la orden termina siendo de un único pedido; en el caso agrupado quedan
 * en null a propósito.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "produccion")
public class ProduccionEntity {

    @Id
    @Column(length = 9)
    private String idop;
    /** Nulo hasta que la producción pasa a EN_PROCESO: mientras no arranca el
     * proceso físico no hay lote que asignar (ver AvanzarEstadoProduccionUseCaseImpl). */
    @Column(length = 40)
    private String lote;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
    /** Escribe la columna "idcepa". */
    @Column(name = "idcepa", length = 10)
    private String idcepa;
    /** FK compuesta: CepaEntity ahora tiene llave primaria (idempresa, idcepa)
     * — ver CepaId. Ambas columnas las escriben `empresa` e `idcepa` de
     * arriba (mismas columnas), esta relación queda solo de lectura porque
     * Hibernate no permite mezclar insertable=true/false dentro del mismo
     * JoinColumns. */
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "idempresa", referencedColumnName = "idempresa", insertable = false, updatable = false),
            @JoinColumn(name = "idcepa", referencedColumnName = "idcepa", insertable = false, updatable = false)
    })
    private CepaEntity cepa;
    @ManyToOne
    @JoinColumn(name = "idpedido")
    private PedidoEntity pedido;
    @ManyToOne
    @JoinColumn(name = "idcliente")
    private ClienteEntity cliente;
    @ManyToOne
    @JoinColumn(name = "idestadoproduccion", nullable = false)
    private EstadoProduccionEntity estadoProduccion;
    @Column(name = "idprofesional")
    private UUID idprofesional;
    private Date fechainicioproceso;
    private Date fechafinproceso;
    /** Nulo hasta "Iniciar producción": se elige junto con el arranque (y la fase), no al crear la orden desde Demanda. */
    @ManyToOne
    @JoinColumn(name = "idmetodoproduccion")
    private MetodoProduccionEntity metodoProduccion;
    /** Nula hasta "Iniciar producción": se elige junto con el arranque, no al crear la orden. */
    @ManyToOne
    @JoinColumn(name = "idestadoprocesoproduccion")
    private EstadoProcesoProduccionEntity estadoProcesoProduccion;
    @Column(nullable = false)
    private boolean enviadoacalidad;
    private Date fechaenviocalidad;
    /** Elegida al finalizar (ver FinalizarProduccionModal); se guarda para
     * usarla recién cuando calidad ACEPTA el lote y se genera el Kardex. */
    private Date fechavencimiento;
    @OneToMany(mappedBy = "produccion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProduccionDetalleEntity> detalles = new ArrayList<>();
    @OneToMany(mappedBy = "produccion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CalidadEntity> calidades = new ArrayList<>();

}
