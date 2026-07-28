package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EstadoProduccionRepository extends JpaRepository<EstadoProduccionEntity, UUID> {

    boolean existsByNombreIgnoreCase(String nombre);

    Optional<EstadoProduccionEntity> findByNombreIgnoreCase(String nombre);

    Optional<EstadoProduccionEntity> findByEmpresaIdempresaAndNombreIgnoreCase(UUID idempresa, String nombre);

    List<EstadoProduccionEntity> findByEmpresaIdempresa(UUID idempresa);
}
