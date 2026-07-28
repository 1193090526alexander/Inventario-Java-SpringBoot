-- Fase 2 (multi-tenancy), Etapa 1: cada tabla de negocio pasa a pertenecer
-- a una empresa. Todo lo que ya existía (creado antes de esta funcionalidad)
-- queda asociado a una empresa "HEXORA" de respaldo, con un id fijo y
-- conocido para que el backend pueda usarlo como fallback de las cuentas
-- ADMIN/USUARIO que no tengan el claim "idempresa" en su token.
INSERT INTO empresa (idempresa, nombre, activo)
VALUES (UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', '')), 'HEXORA', TRUE);

-- ---------------------------------------------------------------------
-- Helper para las tablas cuyo UNIQUE actual quedó con un nombre generado
-- por Hibernate (cliente/especie no tienen migración propia: se crearon
-- con ddl-auto=update antes de que existiera Flyway, ver comentario en
-- application.properties), así que no se puede hacer DROP INDEX <nombre>
-- a ciegas. Este procedimiento busca en information_schema el índice único
-- de esa columna (si existe) y lo elimina antes de crear el nuevo
-- UNIQUE(idempresa, columna).
-- ---------------------------------------------------------------------
DELIMITER $$
CREATE PROCEDURE sp_drop_unique_legado(IN p_tabla VARCHAR(64), IN p_columna VARCHAR(64))
BEGIN
    DECLARE v_indice VARCHAR(64) DEFAULT NULL;

    SELECT index_name INTO v_indice
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = p_tabla
      AND column_name = p_columna
      AND index_name <> 'PRIMARY'
      AND non_unique = 0
    LIMIT 1;

    IF v_indice IS NOT NULL THEN
        SET @sql_drop = CONCAT('ALTER TABLE ', p_tabla, ' DROP INDEX ', v_indice);
        PREPARE stmt FROM @sql_drop;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- ---------------------------------------------------------------------
-- Grupo 1: tablas que solo ganan una columna idempresa (sin cambios de
-- llave primaria) — cliente, especie, tipocultivo, metodoproduccion,
-- tipoanalisis, estadopedido, estadoproduccion, estadoprocesoproduccion,
-- sede, pedido, kardex, calidad.
-- ---------------------------------------------------------------------
ALTER TABLE cliente ADD COLUMN idempresa BINARY(16) NULL;
UPDATE cliente SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE cliente MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE cliente ADD CONSTRAINT fk_cliente_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE especie ADD COLUMN idempresa BINARY(16) NULL;
UPDATE especie SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE especie MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE especie ADD CONSTRAINT fk_especie_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE tipo_cultivo ADD COLUMN idempresa BINARY(16) NULL;
UPDATE tipo_cultivo SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE tipo_cultivo MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE tipo_cultivo ADD CONSTRAINT fk_tipocultivo_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE metodoproduccion ADD COLUMN idempresa BINARY(16) NULL;
UPDATE metodoproduccion SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE metodoproduccion MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE metodoproduccion ADD CONSTRAINT fk_metodoproduccion_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE tipoanalisis ADD COLUMN idempresa BINARY(16) NULL;
UPDATE tipoanalisis SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE tipoanalisis MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE tipoanalisis ADD CONSTRAINT fk_tipoanalisis_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE estadopedido ADD COLUMN idempresa BINARY(16) NULL;
UPDATE estadopedido SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE estadopedido MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE estadopedido ADD CONSTRAINT fk_estadopedido_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE estadoproduccion ADD COLUMN idempresa BINARY(16) NULL;
UPDATE estadoproduccion SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE estadoproduccion MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE estadoproduccion ADD CONSTRAINT fk_estadoproduccion_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE estadoprocesoproduccion ADD COLUMN idempresa BINARY(16) NULL;
UPDATE estadoprocesoproduccion SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE estadoprocesoproduccion MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE estadoprocesoproduccion ADD CONSTRAINT fk_estadoprocesoproduccion_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE sede ADD COLUMN idempresa BINARY(16) NULL;
UPDATE sede SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE sede MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE sede ADD CONSTRAINT fk_sede_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE pedido ADD COLUMN idempresa BINARY(16) NULL;
UPDATE pedido SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE pedido MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE pedido ADD CONSTRAINT fk_pedido_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE kardex ADD COLUMN idempresa BINARY(16) NULL;
UPDATE kardex SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE kardex MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE kardex ADD CONSTRAINT fk_kardex_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

ALTER TABLE calidad ADD COLUMN idempresa BINARY(16) NULL;
UPDATE calidad SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE calidad MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE calidad ADD CONSTRAINT fk_calidad_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

-- ---------------------------------------------------------------------
-- Restricciones UNIQUE que pasan de ser globales a ser por-empresa.
-- ---------------------------------------------------------------------
CALL sp_drop_unique_legado('especie', 'nombre');
ALTER TABLE especie ADD CONSTRAINT uk_especie_empresa_nombre UNIQUE (idempresa, nombre);

CALL sp_drop_unique_legado('cliente', 'nit');
ALTER TABLE cliente ADD CONSTRAINT uk_cliente_empresa_nit UNIQUE (idempresa, nit);
CALL sp_drop_unique_legado('cliente', 'email');
ALTER TABLE cliente ADD CONSTRAINT uk_cliente_empresa_email UNIQUE (idempresa, email);
CALL sp_drop_unique_legado('cliente', 'correorepresentantelegal');
ALTER TABLE cliente ADD CONSTRAINT uk_cliente_empresa_correorep UNIQUE (idempresa, correorepresentantelegal);
CALL sp_drop_unique_legado('cliente', 'documentorepresentante');
ALTER TABLE cliente ADD CONSTRAINT uk_cliente_empresa_documentorep UNIQUE (idempresa, documentorepresentante);

ALTER TABLE estadopedido DROP INDEX uk_estadopedido_nombre;
ALTER TABLE estadopedido ADD CONSTRAINT uk_estadopedido_empresa_nombre UNIQUE (idempresa, nombre);

ALTER TABLE estadoproduccion DROP INDEX uk_estadoproduccion_nombre;
ALTER TABLE estadoproduccion ADD CONSTRAINT uk_estadoproduccion_empresa_nombre UNIQUE (idempresa, nombre);

ALTER TABLE estadoprocesoproduccion DROP INDEX uk_estadoprocesoproduccion_convencion;
ALTER TABLE estadoprocesoproduccion ADD CONSTRAINT uk_estadoprocesoproduccion_empresa_convencion UNIQUE (idempresa, convencion);

ALTER TABLE tipoanalisis DROP INDEX uk_tipoanalisis_nombre;
ALTER TABLE tipoanalisis ADD CONSTRAINT uk_tipoanalisis_empresa_nombre UNIQUE (idempresa, nombre);

DROP PROCEDURE sp_drop_unique_legado;

-- ---------------------------------------------------------------------
-- Grupo 2: cepa pasa a tener llave primaria compuesta (idempresa, idcepa)
-- para que el consecutivo "IH01..." pueda reiniciar en cada empresa sin
-- chocar con el de otra. Las tablas que referencian cepa (cepacliente,
-- produccion, detallepedido) deben referenciar la llave compuesta.
-- ---------------------------------------------------------------------

-- 1) Se sueltan primero los FK simples hacia cepa(idcepa): no se puede
--    quitarle a cepa su primary key mientras alguien la referencie.
ALTER TABLE cepacliente DROP FOREIGN KEY fk_cepacliente_cepa;
ALTER TABLE produccion DROP FOREIGN KEY fk_produccion_cepa;
ALTER TABLE detallepedido DROP FOREIGN KEY fk_detallepedido_cepa;

-- 2) cepa: agrega idempresa, backfill, y la llave primaria pasa a ser
--    compuesta.
ALTER TABLE cepa ADD COLUMN idempresa BINARY(16) NULL;
UPDATE cepa SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE cepa MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE cepa DROP PRIMARY KEY;
ALTER TABLE cepa ADD PRIMARY KEY (idempresa, idcepa);
ALTER TABLE cepa ADD CONSTRAINT fk_cepa_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);

-- 3) cepacliente: gana idempresa (debe coincidir con el de su cliente Y el
--    de su cepa — se valida en la app, ver Etapa 2) y FK compuesta a cepa.
ALTER TABLE cepacliente ADD COLUMN idempresa BINARY(16) NULL;
UPDATE cepacliente SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE cepacliente MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE cepacliente ADD CONSTRAINT fk_cepacliente_cepa_empresa FOREIGN KEY (idempresa, idcepa) REFERENCES cepa (idempresa, idcepa);

-- 4) produccion: ya tiene su propia columna idempresa (Grupo 1 la hubiera
--    agregado si no estuviera enredada con este FK compuesto) — se agrega
--    aquí junto con el resto de este bloque para que quede clara la
--    relación con el FK compuesto a cepa.
ALTER TABLE produccion ADD COLUMN idempresa BINARY(16) NULL;
UPDATE produccion SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE produccion MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE produccion ADD CONSTRAINT fk_produccion_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa);
ALTER TABLE produccion ADD CONSTRAINT fk_produccion_cepa_empresa FOREIGN KEY (idempresa, idcepa) REFERENCES cepa (idempresa, idcepa);

-- 5) detallepedido: gana idempresa (debe coincidir con el de su pedido) y
--    FK compuesta a cepa.
ALTER TABLE detallepedido ADD COLUMN idempresa BINARY(16) NULL;
UPDATE detallepedido SET idempresa = UNHEX(REPLACE('00000000-0000-0000-0000-000000000001', '-', ''));
ALTER TABLE detallepedido MODIFY idempresa BINARY(16) NOT NULL;
ALTER TABLE detallepedido ADD CONSTRAINT fk_detallepedido_cepa_empresa FOREIGN KEY (idempresa, idcepa) REFERENCES cepa (idempresa, idcepa);
