package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MetodoProduccionRepository extends JpaRepository<MetodoProduccionEntity, String> {

    List<MetodoProduccionEntity> findByEmpresaIdempresa(UUID idempresa);

    boolean existsByNombreIgnoreCase(String nombre);

    @Query("SELECT m.idmetodoproduccion FROM MetodoProduccionEntity m WHERE m.idmetodoproduccion LIKE CONCAT(:prefijo, '%')")
    List<String> obtenerIdsConPrefijo(@Param("prefijo") String prefijo);
}
