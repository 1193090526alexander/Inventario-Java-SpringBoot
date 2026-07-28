package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Una fila por empresa registrada (llave primaria = idempresa, ver
 * V26__configuracionempresa_por_empresa.sql). Agrupa parámetros generales de
 * la empresa que no pertenecen a ningún catálogo puntual.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "configuracionempresa")
public class ConfiguracionEmpresaEntity {

    @Id
    private UUID idempresa;
    @Column(nullable = false)
    private Integer litrosporlote;

    private String nombreempresa;
    @Lob
    private String logo;
    private String color;
    private String correo;
    private String telefono;
    private String direccion;
    private String nit;
    private String descripcion;

}
