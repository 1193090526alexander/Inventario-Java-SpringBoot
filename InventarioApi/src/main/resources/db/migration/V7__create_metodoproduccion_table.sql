CREATE TABLE metodoproduccion (
    idmetodoproduccion BINARY(16)   NOT NULL,
    idcodigometodo     BINARY(16)   NOT NULL,
    nombre              VARCHAR(100) NOT NULL,
    PRIMARY KEY (idmetodoproduccion),
    KEY idx_metodoproduccion_idcodigometodo (idcodigometodo),
    CONSTRAINT fk_metodoproduccion_codigometodo FOREIGN KEY (idcodigometodo) REFERENCES codigometodo (idcodigometodo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
