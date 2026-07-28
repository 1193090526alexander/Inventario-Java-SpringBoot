package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProduccionRepository extends JpaRepository<ProduccionEntity, String> {

    List<ProduccionEntity> findByEmpresaIdempresa(UUID idempresa);

    @Query("SELECT p.idop FROM ProduccionEntity p WHERE p.idop LIKE CONCAT(:prefijo, '%')")
    List<String> obtenerIdsConPrefijo(@Param("prefijo") String prefijo);

    @Query("SELECT p.lote FROM ProduccionEntity p WHERE p.lote LIKE CONCAT(:prefijo, '%')")
    List<String> obtenerLotesConPrefijo(@Param("prefijo") String prefijo);
}
