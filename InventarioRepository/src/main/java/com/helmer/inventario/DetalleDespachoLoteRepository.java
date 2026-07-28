package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DetalleDespachoLoteRepository extends JpaRepository<DetalleDespachoLoteEntity, UUID> {

    List<DetalleDespachoLoteEntity> findByDetalleDespachoIddetalledespacho(UUID iddetalledespacho);

    List<DetalleDespachoLoteEntity> findByDespachoIdespacho(String idespacho);

    /** Cuánto de esa fila de Kardex ya está comprometido en despachos (de
     * cualquier pedido) — para no dejar asignar más de lo que hay. */
    @Query("SELECT COALESCE(SUM(l.cantidadasignada), 0) FROM DetalleDespachoLoteEntity l WHERE l.kardex.idkardex = :idkardex")
    Integer sumCantidadAsignadaByKardexIdkardex(@Param("idkardex") UUID idkardex);
}
