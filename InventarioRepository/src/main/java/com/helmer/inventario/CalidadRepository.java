package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CalidadRepository extends JpaRepository<CalidadEntity, UUID> {

    Optional<CalidadEntity> findByProduccionIdopAndResultadoIsNull(String idop);
}
