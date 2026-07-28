package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "pedido")
public class PedidoEntity {

    @Id
    @Column(length = 10)
    private String idpedido;
    @ManyToOne
    @JoinColumn(name = "idcliente", nullable = false)
    private ClienteEntity cliente;
    @Column(nullable = false)
    private Date fechasolicitud;
    @ManyToOne
    @JoinColumn(name = "idsede", nullable = false)
    private SedeEntity sede;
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
