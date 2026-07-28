-- Relación N a N entre cliente y cepa: un cliente no puede tener la misma cepa
-- repetida (UNIQUE sobre idcliente+idcepa); una cepa puede quedar en 0 o muchas
-- filas. No se define ON DELETE CASCADE en idcepa a propósito: cuando una cepa
-- se inactiva es un UPDATE (no un DELETE físico de cepa), así que la limpieza de
-- estas filas la hace la aplicación (EstadoCepaUseCaseImpl) en la misma
-- transacción del cambio de estado.
CREATE TABLE cepacliente (
    id        BINARY(16)  NOT NULL,
    idcliente BINARY(16)  NOT NULL,
    idcepa    VARCHAR(10) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cepacliente_cliente_cepa (idcliente, idcepa),
    KEY idx_cepacliente_idcepa (idcepa),
    CONSTRAINT fk_cepacliente_cliente FOREIGN KEY (idcliente) REFERENCES cliente (idcliente),
    CONSTRAINT fk_cepacliente_cepa FOREIGN KEY (idcepa) REFERENCES cepa (idcepa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
