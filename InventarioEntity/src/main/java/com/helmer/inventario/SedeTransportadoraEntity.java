package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "sedetransportadora")
public class SedeTransportadoraEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idsedetransportadora;
    @ManyToOne
    @JoinColumn(name = "idempresatransportadora", nullable = false)
    private EmpresaTransportadoraEntity empresaTransportadora;
    @Column(nullable = false, length = 150)
    private String nombresede;
    @Column(nullable = false, length = 150)
    private String direccion;
    @ManyToOne
    @JoinColumn(name = "idmunicipio", nullable = false)
    private MunicipioEntity municipio;
    @Column(length = 20)
    private String telefono;
    @Column(length = 150)
    private String personacontacto;
    @Column(nullable = false)
    private boolean activa;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;
}
