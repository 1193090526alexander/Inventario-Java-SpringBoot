-- Se elimina el catálogo separado de códigos de método: método de
-- producción pasa a ser autosuficiente, con su propio id de negocio
-- ("L" + consecutivo desde 0, ver RegistrarMetodoProduccionUseCaseImpl) en
-- vez de un UUID + referencia a codigometodo. No había datos reales en
-- producción todavía, así que se recrea la tabla en vez de migrar filas.
ALTER TABLE produccion DROP FOREIGN KEY fk_produccion_metodoproduccion;
ALTER TABLE metodoproduccion DROP FOREIGN KEY fk_metodoproduccion_codigometodo;
DROP TABLE metodoproduccion;
DROP TABLE codigometodo;

CREATE TABLE metodoproduccion (
    idmetodoproduccion VARCHAR(10)  NOT NULL,
    nombre              VARCHAR(100) NOT NULL,
    PRIMARY KEY (idmetodoproduccion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE produccion MODIFY COLUMN idmetodoproduccion VARCHAR(10) NOT NULL;
ALTER TABLE produccion ADD CONSTRAINT fk_produccion_metodoproduccion
    FOREIGN KEY (idmetodoproduccion) REFERENCES metodoproduccion (idmetodoproduccion);
