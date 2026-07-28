package com.helmer.inventario;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Value Object embebido: copia (snapshot) de la dirección de envío de la
 * {@link SedeEntity} del pedido, tomada en el momento de asignar el pedido al
 * despacho (Paso 2). Deliberadamente NO es una FK viva a sede — si el
 * cliente edita su sede después, los despachos ya creados no deben cambiar
 * de dirección retroactivamente. Nullable: un despacho en BORRADOR (Paso 1)
 * todavía no tiene pedido, así que tampoco tiene dirección.
 */
@Data
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class DireccionEnvioEmbeddable {

    @Column(name = "direcciondireccion", length = 150)
    private String direccion;
    @Column(name = "direccionmunicipio", length = 150)
    private String municipio;
    @Column(name = "direccionreferencia", length = 150)
    private String referencia;
    @Column(name = "direccioncontactonombre", length = 150)
    private String nombreContacto;
    @Column(name = "direccioncontactotelefono", length = 20)
    private String telefonoContacto;
}
