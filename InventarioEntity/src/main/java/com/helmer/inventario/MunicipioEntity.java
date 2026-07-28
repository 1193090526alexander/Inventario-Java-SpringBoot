package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "municipio")
public class MunicipioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idmunicipio;
    private String nombre;
    @ManyToOne
    @JoinColumn(name = "iddepartamento")
    private DepartamentoEntity departamento;
}
