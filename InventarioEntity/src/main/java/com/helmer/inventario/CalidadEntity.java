package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.UUID;

/**
 * Evaluación de calidad de un lote de producción. Puede haber más de una
 * fila para la misma {@link ProduccionEntity}: si un intento se rechaza, la
 * producción se reinicia (ver EvaluarCalidadUseCaseImpl) y se registra un
 * nuevo análisis para el siguiente intento. {@code lote} queda copiado en
 * el momento del registro porque {@code producción.lote} se limpia si el
 * análisis se rechaza. {@code resultado}/{@code fechaevaluacion} quedan
 * nulos hasta que se evalúa (Aceptar/Rechazar); antes de eso el análisis
 * está "pendiente".
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "calidad")
public class CalidadEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idcalidad;
    @ManyToOne
    @JoinColumn(name = "idop", nullable = false)
    private ProduccionEntity produccion;
    @Column(nullable = false, length = 40)
    private String lote;
    @ManyToOne
    @JoinColumn(name = "idtipoanalisis", nullable = false)
    private TipoAnalisisEntity tipoAnalisis;
    @Column(nullable = false)
    private Double esporasml;
    @Column(nullable = false)
    private Double ufcml;
    @Column(nullable = false, length = 30)
    private String dilucion;
    @Column(nullable = false)
    private Integer ncolonias;
    @Column(nullable = false)
    private Integer ncoloniasdilucion;
    @Column(nullable = false)
    private Double pureza;
    @Column(length = 1000)
    private String observacion;
    @Column(nullable = false, length = 150)
    private String usuarioanalisis;
    @Column(nullable = false)
    private Date fecharegistro;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ResultadoCalidad resultado;
    private Date fechaevaluacion;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
