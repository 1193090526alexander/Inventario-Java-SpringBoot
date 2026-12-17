package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "pedido")
public class PedidoEntity {

    @Id
    @Column(length = 10)
    private String idpedido;
    // Nulo cuando el pedido es una reserva interna hecha por un empleado (ver
    // idempleado) en vez de un pedido de cliente: exactamente uno de los dos
    // queda lleno (PedidoValidator).
    @ManyToOne
    @JoinColumn(name = "idcliente")
    private ClienteEntity cliente;
    @Column(nullable = false)
    private Date fechasolicitud;
    // Nulo junto con cliente: una reserva interna no se envía a ninguna sede.
    @ManyToOne
    @JoinColumn(name = "idsede")
    private SedeEntity sede;
    // Id de Keycloak del empleado a cargo, cuando el pedido no tiene cliente
    // (mismo patrón que ProduccionEntity.idprofesional: no hay tabla local
    // de empleados, Keycloak es el dueño de la cuenta).
    @Column(name = "idempleado")
    private UUID idempleado;
    @Column(nullable = false)
    private Date fechaenvio;
    @ManyToOne
    @JoinColumn(name = "idestadopedido", nullable = false)
    private EstadoPedidoEntity estadoPedido;
    @Column(nullable = false)
    private boolean pedidoanticipado;
    @Column(nullable = false)
    private boolean enviosparciales;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedidoEntity> detalles = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
