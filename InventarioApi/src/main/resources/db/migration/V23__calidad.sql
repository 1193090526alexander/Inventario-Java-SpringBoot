-- La fecha de vencimiento del lote se elige al finalizar la producción
-- (ver FinalizarProduccionModal), pero ya no se usa de inmediato para
-- generar el Kardex: el Kardex ahora solo se genera si calidad ACEPTA el
-- lote (ver EvaluarCalidadUseCaseImpl), así que hay que guardarla hasta
-- ese momento en vez de solo pasarla de largo.
ALTER TABLE produccion
    ADD COLUMN fechavencimiento DATETIME(6) NULL;

-- Catálogo de tipos de análisis de calidad (ej. "Conteo de esporas"),
-- elegido al registrar cada análisis.
CREATE TABLE tipoanalisis (
    idtipoanalisis BINARY(16)   NOT NULL,
    nombre         VARCHAR(150) NOT NULL,
    PRIMARY KEY (idtipoanalisis),
    CONSTRAINT uk_tipoanalisis_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Evaluación de calidad de un lote de producción. Puede haber más de un
-- registro para la misma OP: si un intento se rechaza, la producción se
-- reinicia (ver EvaluarCalidadUseCaseImpl) y se vuelve a registrar un
-- análisis para el nuevo intento. "lote" queda copiado en el momento del
-- registro porque produccion.lote se limpia si el análisis se rechaza.
-- resultado/fechaevaluacion quedan nulos hasta que se evalúa (Aceptar o
-- Rechazar); antes de eso el análisis está "pendiente".
CREATE TABLE calidad (
    idcalidad         BINARY(16)    NOT NULL,
    idop              VARCHAR(9)    NOT NULL,
    lote              VARCHAR(40)   NOT NULL,
    idtipoanalisis    BINARY(16)    NOT NULL,
    esporasml         DOUBLE        NOT NULL,
    ufcml             DOUBLE        NOT NULL,
    dilucion          VARCHAR(30)   NOT NULL,
    ncolonias         INT           NOT NULL,
    ncoloniasdilucion INT           NOT NULL,
    pureza            DOUBLE        NOT NULL,
    observacion       VARCHAR(1000) NULL,
    usuarioanalisis   VARCHAR(150)  NOT NULL,
    fecharegistro     DATETIME(6)   NOT NULL,
    resultado         VARCHAR(20)   NULL,
    fechaevaluacion   DATETIME(6)   NULL,
    PRIMARY KEY (idcalidad),
    KEY idx_calidad_idop (idop),
    KEY idx_calidad_idtipoanalisis (idtipoanalisis),
    CONSTRAINT fk_calidad_produccion FOREIGN KEY (idop) REFERENCES produccion (idop),
    CONSTRAINT fk_calidad_tipoanalisis FOREIGN KEY (idtipoanalisis) REFERENCES tipoanalisis (idtipoanalisis)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
