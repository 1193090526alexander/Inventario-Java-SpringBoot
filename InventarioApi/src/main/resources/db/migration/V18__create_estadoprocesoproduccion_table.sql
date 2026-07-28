-- Fases físicas del proceso de producción (ej. Inoculación, Fermentación,
-- Cosecha). Cada una tiene una "convención" (código corto) que se usa al
-- armar el nombre del lote cuando la producción arranca (ver
-- AvanzarEstadoProduccionUseCaseImpl).
CREATE TABLE estadoprocesoproduccion (
    id          BINARY(16)  NOT NULL,
    convencion  VARCHAR(10) NOT NULL,
    significado VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_estadoprocesoproduccion_convencion (convencion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
