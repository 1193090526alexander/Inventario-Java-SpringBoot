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
@Table(
        name = "empresatransportadora",
        uniqueConstraints = @UniqueConstraint(name = "uk_empresatransportadora_empresa_nit", columnNames = {"idempresa", "nit"})
)
public class EmpresaTransportadoraEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idempresatransportadora;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(nullable = false, length = 30)
    private String nit;
    @Column(nullable = false, length = 20)
    private String telefono;
    @Column(length = 150)
    private String correo;
    @Column(nullable = false)
    private boolean activa;
    @OneToMany(mappedBy = "empresaTransportadora", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SedeTransportadoraEntity> sedes = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
}
