package com.helmer.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface KardexRepository extends JpaRepository<KardexEntity, UUID> {

    List<KardexEntity> findByProduccionCepaIdcepaAndTipoKardex(String idcepa, TipoKardex tipoKardex);

    List<KardexEntity> findByEmpresaIdempresa(UUID idempresa);

    boolean existsByDetalleIddetalleAndTipoKardex(UUID iddetalle, TipoKardex tipoKardex);

    /** Filas de Kardex reservadas para una línea de pedido puntual — son las
     * elegibles para repartir en DetalleDespachoLote (Paso 3 de Despachos). */
    List<KardexEntity> findByDetalleIddetalleAndTipoKardex(UUID iddetalle, TipoKardex tipoKardex);

    /** Cuánto de la demanda de una línea de pedido ya está cubierto por
     * Kardex reservado — la base del cálculo "pedido 100% disponible"
     * (VerificadorDisponibilidadPedido, módulo Despachos). */
    @Query("SELECT COALESCE(SUM(k.cantidad), 0) FROM KardexEntity k WHERE k.detalle.iddetalle = :iddetalle AND k.tipoKardex = :tipoKardex")
    Integer sumCantidadByDetalleIddetalleAndTipoKardex(@Param("iddetalle") UUID iddetalle, @Param("tipoKardex") TipoKardex tipoKardex);
}
