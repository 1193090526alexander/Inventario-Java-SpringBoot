package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DespachoHistorialEstadoRepository extends JpaRepository<DespachoHistorialEstadoEntity, UUID> {

    List<DespachoHistorialEstadoEntity> findByDespachoIdespachoOrderByFechaAsc(String idespacho);
}
