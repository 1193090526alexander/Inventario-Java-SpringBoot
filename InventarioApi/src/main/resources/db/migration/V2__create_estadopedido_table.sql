CREATE TABLE estadopedido (
    idestadopedido BINARY(16) NOT NULL,
    nombre         VARCHAR(50) NOT NULL,
    PRIMARY KEY (idestadopedido),
    UNIQUE KEY uk_estadopedido_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
