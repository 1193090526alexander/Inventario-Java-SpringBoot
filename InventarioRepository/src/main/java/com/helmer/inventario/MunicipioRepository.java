package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface MunicipioRepository extends JpaRepository<MunicipioEntity, UUID> {
    boolean existsByNombreIgnoreCase(String nombre);
}
