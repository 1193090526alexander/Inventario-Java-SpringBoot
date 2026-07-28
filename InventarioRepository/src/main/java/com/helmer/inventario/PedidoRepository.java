package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PedidoRepository extends JpaRepository<PedidoEntity, String> {

    @Query("SELECT p.idpedido FROM PedidoEntity p WHERE p.idpedido LIKE CONCAT(:prefijo, '%')")
    List<String> obtenerIdsConPrefijo(@Param("prefijo") String prefijo);

    List<PedidoEntity> findByClienteIdcliente(UUID idcliente);

    List<PedidoEntity> findByEmpresaIdempresa(UUID idempresa);
}
