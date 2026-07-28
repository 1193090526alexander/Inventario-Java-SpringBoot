package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.UUID;

/**
 * Una fila por cada cambio de estado de un despacho (regla de negocio: todo
 * cambio de estado debe quedar registrado para auditoría). La escribe un
 * listener de los eventos de dominio del despacho, no los use cases
 * directamente — ver com.helmer.inventario.listener.despacho.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "despachohistorialestado")
public class DespachoHistorialEstadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idhistorial;
    @ManyToOne
    @JoinColumn(name = "idespacho", nullable = false)
    private DespachoEntity despacho;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EstadoDespacho estadoanterior;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoDespacho estadonuevo;
    @Column(nullable = false, length = 190)
    private String usuario;
    @Column(nullable = false)
    private Date fecha;
    @Column(length = 1000)
    private String observaciones;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
}
