package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProduccionDetalleRepository extends JpaRepository<ProduccionDetalleEntity, UUID> {

    List<ProduccionDetalleEntity> findByProduccionIdop(String idop);

    boolean existsByDetalleIddetalle(UUID iddetalle);
}
