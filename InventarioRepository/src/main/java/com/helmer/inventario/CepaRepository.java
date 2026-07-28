package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CepaRepository extends JpaRepository<CepaEntity, CepaId> {

    @Query("SELECT c.idcepa FROM CepaEntity c WHERE c.idempresa = :idempresa")
    List<String> obtenerTodosLosIdsDeEmpresa(@Param("idempresa") UUID idempresa);

    List<CepaEntity> findByIdempresa(UUID idempresa);
}
