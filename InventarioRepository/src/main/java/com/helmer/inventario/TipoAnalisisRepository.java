package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TipoAnalisisRepository extends JpaRepository<TipoAnalisisEntity, UUID> {

    List<TipoAnalisisEntity> findByEmpresaIdempresa(UUID idempresa);

    boolean existsByNombreIgnoreCase(String nombre);
}
