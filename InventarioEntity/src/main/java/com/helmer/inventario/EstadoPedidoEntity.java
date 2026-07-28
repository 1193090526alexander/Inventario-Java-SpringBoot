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
@Table(
        name = "estadopedido",
        uniqueConstraints = @UniqueConstraint(name = "uk_estadopedido_empresa_nombre", columnNames = {"idempresa", "nombre"})
)
public class EstadoPedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idestadopedido;
    @Column(nullable = false, length = 50)
    private String nombre;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
