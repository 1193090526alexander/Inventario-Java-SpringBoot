-- Fase 2, Etapa 3: configuracionempresa deja de ser una tabla singleton
-- (una sola fila, id fijo = 1) y pasa a tener una fila por empresa
-- registrada, igual que el resto de las tablas de negocio. Antes de este
-- cambio TODAS las empresas leían y escribían la misma fila (por eso se
-- veían "mezcladas" desde el frontend).
ALTER TABLE configuracionempresa ADD COLUMN idempresa BINARY(16) NULL;
UPDATE configuracionempresa SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', '')) WHERE id = 1;

-- Empresas que ya se habían registrado (SUPERADMIN, Fase 1/2) antes de esta
-- etapa todavía no tienen fila de configuración: se les crea una con los
-- mismos litros por lote de la fila legado y su nombre ya registrado.
SET @siguiente_id := (SELECT COALESCE(MAX(id), 0) FROM configuracionempresa);
INSERT INTO configuracionempresa (id, litrosporlote, nombreempresa, idempresa)
SELECT (@siguiente_id := @siguiente_id + 1), 0, e.nombre, e.idempresa
FROM empresa e
WHERE NOT EXISTS (SELECT 1 FROM configuracionempresa c WHERE c.idempresa = e.idempresa)
ORDER BY e.idempresa;

ALTER TABLE configuracionempresa MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE configuracionempresa DROP PRIMARY KEY;
ALTER TABLE configuracionempresa DROP COLUMN id;
ALTER TABLE configuracionempresa ADD PRIMARY KEY (idempresa);
ALTER TABLE configuracionempresa ADD CONSTRAINT fk_configuracionempresa_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);
