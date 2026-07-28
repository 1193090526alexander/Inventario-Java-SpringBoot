package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Raíz del agregado Despacho. idespacho es un consecutivo propio del negocio
 * (igual que idpedido/idop en Pedido/Producción), no un UUID.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "despacho")
public class DespachoEntity {

    @Id
    @Column(length = 15)
    private String idespacho;
    /** Null hasta el Paso 2 del flujo (Agregar pedido) — un despacho nace en
     * BORRADOR sin pedido asignado todavía. */
    @ManyToOne
    @JoinColumn(name = "idpedido")
    private PedidoEntity pedido;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoDespacho estado;
    @Column(nullable = false)
    private Date fechaestimada;
    private Date fechareal;
    @Column(nullable = false)
    private Integer cantidadtotalpendiente;
    @Column(nullable = false)
    private Integer cantidadtotalconfirmada;
    @Embedded
    private DireccionEnvioEmbeddable direccionEnvio;
    @Column(nullable = false, length = 190)
    private String idresponsable;
    @Column(length = 190)
    private String idvalidador;
    @ManyToOne
    @JoinColumn(name = "idempresatransportadora")
    private EmpresaTransportadoraEntity empresaTransportadora;
    @ManyToOne
    @JoinColumn(name = "idsedetransportadora")
    private SedeTransportadoraEntity sedeTransportadora;
    @Column(length = 150)
    private String domiciliarionombre;
    @Column(length = 60)
    private String guiaenvio;
    @Column(length = 1000)
    private String observaciones;
    @Column(nullable = false)
    private Date fechacreacion;
    @Column(nullable = false, length = 190)
    private String creadopor;
    @OneToMany(mappedBy = "despacho", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleDespachoEntity> detalles = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
}
