package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EstadoPedidoRepository extends JpaRepository<EstadoPedidoEntity, UUID> {

    boolean existsByNombreIgnoreCase(String nombre);

    Optional<EstadoPedidoEntity> findByNombreIgnoreCase(String nombre);

    Optional<EstadoPedidoEntity> findByEmpresaIdempresaAndNombreIgnoreCase(UUID idempresa, String nombre);

    List<EstadoPedidoEntity> findByEmpresaIdempresa(UUID idempresa);
}
