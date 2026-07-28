-- Empresa registrada por HEXORA (SUPERADMIN) en la plataforma. empresa_modulo
-- guarda, como texto plano, cuáles de los grupos del menú (ver NAV_GROUPS en
-- el frontend) tiene habilitados esa empresa; la fila presente = habilitado,
-- ausente = deshabilitado.
CREATE TABLE empresa (
    idempresa BINARY(16)   NOT NULL,
    nombre    VARCHAR(150) NOT NULL,
    activo    BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (idempresa),
    UNIQUE KEY uk_empresa_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE empresa_modulo (
    id        BINARY(16)  NOT NULL,
    idempresa BINARY(16)  NOT NULL,
    modulo    VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_empresa_modulo_empresa_modulo (idempresa, modulo),
    CONSTRAINT fk_empresa_modulo_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
