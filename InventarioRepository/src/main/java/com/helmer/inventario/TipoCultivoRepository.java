package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public interface TipoCultivoRepository extends JpaRepository<TipoCultivoEntity, UUID> {
    List<TipoCultivoEntity> findByEmpresaIdempresa(UUID idempresa);

    boolean existsByTipoIgnoreCase(String tipo);
}
