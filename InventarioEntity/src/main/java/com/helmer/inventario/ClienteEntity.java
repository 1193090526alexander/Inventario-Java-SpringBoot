package com.helmer.inventario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.UUID;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "cliente",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_cliente_empresa_nit", columnNames = {"idempresa", "nit"}),
                @UniqueConstraint(name = "uk_cliente_empresa_email", columnNames = {"idempresa", "email"}),
                @UniqueConstraint(name = "uk_cliente_empresa_correorep", columnNames = {"idempresa", "correorepresentantelegal"}),
                @UniqueConstraint(name = "uk_cliente_empresa_documentorep", columnNames = {"idempresa", "documentorepresentante"}),
        }
)
public class ClienteEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idcliente;
    @Column(nullable = false, length = 100)
    private String finca;
    @Column(nullable = false, length = 20)
    private String nit;
    @Column(nullable = false, length = 15)
    private String contacto;
    @Column(nullable = false, length = 150)
    private String email;
    @Column(nullable = false, length = 100)
    private String representantelegal;
    @Column(nullable = false, length = 150)
    private String correorepresentantelegal;
    @Column(nullable = false, length = 15)
    private String documentorepresentante;
    @JoinColumn(name = "idmunicipio", nullable = false)
    @ManyToOne
    private MunicipioEntity municipio;
    @Column(nullable = false, length = 150)
    private String direccion;
    @Column(nullable = false)
    private Date fechainiciocontrato;
    private Date fechainicioproduccion;
    @ManyToOne
    @JoinColumn(name = "idtipocultivo", nullable = false)
    private TipoCultivoEntity tipoCultivo;
    private boolean contratovigente;
    private boolean estado;
    private boolean bloqueo_cartera;
    @ManyToOne
    @JoinColumn(name = "idempresa", nullable = false)
    private EmpresaEntity empresa;

}
