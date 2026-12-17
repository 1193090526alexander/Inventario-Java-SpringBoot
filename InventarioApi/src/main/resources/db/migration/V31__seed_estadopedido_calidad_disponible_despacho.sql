-- Nuevos estados de pedido para completar el ciclo de vida por línea
-- (DetallePedido) hasta el despacho: EN_CALIDAD (línea enviada a análisis
-- de calidad), DISPONIBLE (kardex generado, lista para despacho) y
-- EN_DESPACHO (asignada a un despacho en preparación). Mismo patrón que
-- V14__seed_estadopedido_en_produccion.sql, pero ahora por-empresa (una
-- fila por empresa existente).
INSERT INTO estadopedido (idestadopedido, idempresa, nombre)
SELECT UUID_TO_BIN(UUID()), e.idempresa, 'EN_CALIDAD' FROM empresa e;

INSERT INTO estadopedido (idestadopedido, idempresa, nombre)
SELECT UUID_TO_BIN(UUID()), e.idempresa, 'DISPONIBLE' FROM empresa e;

INSERT INTO estadopedido (idestadopedido, idempresa, nombre)
SELECT UUID_TO_BIN(UUID()), e.idempresa, 'EN_DESPACHO' FROM empresa e;
