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
@Table(name = "sede")
public class SedeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idsede;
    @Column(nullable = false, length = 100)
    private String nombresede;
    @JoinColumn(name = "idmunicipio", nullable = false)
    @ManyToOne
    private MunicipioEntity municipio;
    @Column(nullable = false, length = 150)
    private String direccion;
    @Column(length = 150)
    private String referenciaespecifica;
    @Column(nullable = false, length = 100)
    private String nombrecontacto;
    @Column(nullable = false, length = 15)
    private String telefonocontacto;
    @Column(nullable = false, length = 150)
    private String correocontacto;
    @Column(nullable = false)
    private boolean principal;
    @JoinColumn(name = "idcliente", nullable = false)
    @ManyToOne
    private ClienteEntity cliente;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
