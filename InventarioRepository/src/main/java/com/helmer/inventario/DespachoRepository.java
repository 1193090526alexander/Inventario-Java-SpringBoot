package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DespachoRepository extends JpaRepository<DespachoEntity, String> {

    @Query("SELECT d.idespacho FROM DespachoEntity d WHERE d.idespacho LIKE CONCAT(:prefijo, '%')")
    List<String> obtenerIdsConPrefijo(@Param("prefijo") String prefijo);

    List<DespachoEntity> findByEmpresaIdempresa(UUID idempresa);

    /** Un pedido solo puede tener un despacho "activo" a la vez — activo =
     * cualquier estado que no sea ENTREGADO ni CANCELADO. */
    boolean existsByPedidoIdpedidoAndEstadoNotIn(String idpedido, List<EstadoDespacho> estadosFinales);

    /** El despacho "en camino" de un pedido, si tiene uno — usado para que el
     * cliente confirme la entrega desde su propio pedido sin tener que
     * conocer el id del despacho. */
    Optional<DespachoEntity> findByPedidoIdpedidoAndEstado(String idpedido, EstadoDespacho estado);
}
