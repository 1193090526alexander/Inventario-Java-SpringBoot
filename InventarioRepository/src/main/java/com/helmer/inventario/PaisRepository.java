package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaisRepository extends JpaRepository<PaisEntity, UUID> {
    boolean existsByNombreIgnoreCase(String nombre);
    Optional<PaisEntity> findByNombreIgnoreCase(String nombre);
}
