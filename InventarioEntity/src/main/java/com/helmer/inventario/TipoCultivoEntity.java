package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
@Entity
@Table(name = "tipo_cultivo")
@Data
@AllArgsConstructor
@NoArgsConstructor

public class TipoCultivoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idtipocultivo;
    private String tipo;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
