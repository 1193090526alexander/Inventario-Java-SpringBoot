CREATE TABLE codigometodo (
    idcodigometodo BINARY(16)  NOT NULL,
    nombre         VARCHAR(50) NOT NULL,
    PRIMARY KEY (idcodigometodo),
    UNIQUE KEY uk_codigometodo_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
