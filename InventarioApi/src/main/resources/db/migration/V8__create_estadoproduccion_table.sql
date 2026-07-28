CREATE TABLE estadoproduccion (
    idestadoproduccion BINARY(16)  NOT NULL,
    nombre              VARCHAR(50) NOT NULL,
    PRIMARY KEY (idestadoproduccion),
    UNIQUE KEY uk_estadoproduccion_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
