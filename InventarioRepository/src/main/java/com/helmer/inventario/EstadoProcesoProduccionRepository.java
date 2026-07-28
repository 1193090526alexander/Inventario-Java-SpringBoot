package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EstadoProcesoProduccionRepository extends JpaRepository<EstadoProcesoProduccionEntity, UUID> {

    List<EstadoProcesoProduccionEntity> findByEmpresaIdempresa(UUID idempresa);

    boolean existsByConvencionIgnoreCase(String convencion);
}
