package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "detalledespacho")
public class DetalleDespachoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID iddetalledespacho;
    @ManyToOne
    @JoinColumn(name = "idespacho", nullable = false)
    private DespachoEntity despacho;
    @ManyToOne
    @JoinColumn(name = "iddetallepedido", nullable = false)
    private DetallePedidoEntity detallePedido;
    @Column(nullable = false)
    private Integer cantidadsolicitada;
    @Column(nullable = false)
    private Integer cantidadpendiente;
    @Column(nullable = false)
    private Integer cantidadconfirmada;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoDetalleDespacho estado;
    @Column(length = 500)
    private String observaciones;
    @OneToMany(mappedBy = "detalleDespacho", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleDespachoLoteEntity> lotes = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
}
