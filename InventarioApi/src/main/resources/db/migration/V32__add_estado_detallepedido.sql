-- Cada línea de pedido (detallepedido) pasa a tener su propio estado, en
-- vez de depender únicamente del estadoPedido del pedido completo (que
-- forzaba TODO el pedido a EN_PRODUCCION apenas una sola línea entraba a
-- producción — ver RegistrarProduccionUseCaseImpl). Reusa el mismo
-- catálogo estadopedido (mismo vocabulario: PENDIENTE, EN_PRODUCCION,
-- EN_CALIDAD, DISPONIBLE, EN_DESPACHO, ENVIADO, ENTREGADO, CANCELADO) en
-- vez de crear un catálogo nuevo; el estado del pedido ahora se calcula a
-- partir del de sus líneas (ver RecalculadorEstadoPedido).
ALTER TABLE detallepedido ADD COLUMN idestadodetallepedido BINARY(16) NULL;
ALTER TABLE detallepedido ADD CONSTRAINT fk_detallepedido_estado FOREIGN KEY (idestadodetallepedido) REFERENCES estadopedido (idestadopedido);

-- Backfill best-effort a partir del estado actual del pedido padre (única
-- señal histórica disponible); de aquí en adelante cada línea evoluciona
-- de forma independiente.
UPDATE detallepedido d
JOIN pedido p ON p.idpedido = d.idpedido
JOIN estadopedido pe ON pe.idestadopedido = p.idestadopedido
JOIN estadopedido de
     ON de.idempresa = d.idempresa
    AND de.nombre = CASE
        WHEN pe.nombre = 'ENTREGADO' THEN 'ENTREGADO'
        WHEN pe.nombre = 'ENVIADO' THEN 'ENVIADO'
        WHEN pe.nombre = 'EN_PRODUCCION' THEN 'EN_PRODUCCION'
        WHEN pe.nombre = 'CANCELADO' THEN 'CANCELADO'
        ELSE 'PENDIENTE'
    END
SET d.idestadodetallepedido = de.idestadopedido
WHERE d.idestadodetallepedido IS NULL;

-- Red de seguridad: cualquier línea que no haya calzado arriba (pedido
-- huérfano, estado del pedido sin equivalente, etc.) cae a PENDIENTE de su
-- propia empresa, para que el ALTER final nunca falle por un NULL suelto.
UPDATE detallepedido d
JOIN estadopedido de ON de.idempresa = d.idempresa AND de.nombre = 'PENDIENTE'
SET d.idestadodetallepedido = de.idestadopedido
WHERE d.idestadodetallepedido IS NULL;

ALTER TABLE detallepedido MODIFY idestadodetallepedido BINARY(16) NOT NULL;
