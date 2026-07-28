package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Reparto de un {@link DetalleDespachoEntity} entre uno o varios lotes de
 * Kardex. idespacho queda denormalizado a propósito (evita un join extra al
 * listar todo lo asignado en un despacho).
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "detalledespacholote")
public class DetalleDespachoLoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID iddetalledespacholote;
    @ManyToOne
    @JoinColumn(name = "idespacho", nullable = false)
    private DespachoEntity despacho;
    @ManyToOne
    @JoinColumn(name = "iddetalledespacho", nullable = false)
    private DetalleDespachoEntity detalleDespacho;
    @ManyToOne
    @JoinColumn(name = "idkardex", nullable = false)
    private KardexEntity kardex;
    @Column(nullable = false)
    private Integer cantidadasignada;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
}
