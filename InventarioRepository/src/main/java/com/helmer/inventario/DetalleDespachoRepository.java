package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface    DetalleDespachoRepository extends JpaRepository<DetalleDespachoEntity, UUID> {

    List<DetalleDespachoEntity> findByDespachoIdespacho(String idespacho);

    /** "¿Todavía falta algún producto por empacar?" — usado para decidir si
     * el despacho ya puede pasar de EN_PREPARACION a EN_VALIDACION. */
    boolean existsByDespachoIdespachoAndEstadoNot(String idespacho, EstadoDetalleDespacho estado);
}
