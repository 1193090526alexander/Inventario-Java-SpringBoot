-- Estas 8 tablas (pais, departamento, municipio, tipo_cultivo, especie,
-- cliente, sede, cepa) se crearon originalmente con Hibernate en modo
-- ddl-auto=update, ANTES de que este proyecto usara Flyway. Ninguna
-- migracion las crea desde cero: V1 (cepacliente) ya asume que "cliente" y
-- "cepa" existen, V4/V10 asumen "sede"/"cepa"/"cliente", etc. Sin esta
-- migracion el proyecto no se puede desplegar en una base de datos
-- realmente vacia (que es justo lo que se necesito reconstruir aqui).
--
-- El contenido refleja el estado de estas tablas tal como lo esperaban las
-- migraciones siguientes (antes de que V25 les agregue idempresa/PK
-- compuesta) — no llevan las columnas/constraints que V25 agrega despues,
-- para que esa migracion las aplique normalmente sobre esto.

CREATE TABLE pais (
    idpais BINARY(16)   NOT NULL,
    nombre VARCHAR(255) NULL,
    PRIMARY KEY (idpais)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE departamento (
    iddepartamento BINARY(16)   NOT NULL,
    nombre         VARCHAR(255) NULL,
    idpais         BINARY(16)   NULL,
    PRIMARY KEY (iddepartamento),
    KEY idx_departamento_idpais (idpais),
    CONSTRAINT fk_departamento_pais FOREIGN KEY (idpais) REFERENCES pais (idpais)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE municipio (
    idmunicipio    BINARY(16)   NOT NULL,
    nombre         VARCHAR(255) NULL,
    iddepartamento BINARY(16)   NULL,
    PRIMARY KEY (idmunicipio),
    KEY idx_municipio_iddepartamento (iddepartamento),
    CONSTRAINT fk_municipio_departamento FOREIGN KEY (iddepartamento) REFERENCES departamento (iddepartamento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tipo_cultivo (
    idtipocultivo BINARY(16)   NOT NULL,
    tipo          VARCHAR(255) NULL,
    PRIMARY KEY (idtipocultivo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE especie (
    idespecie BINARY(16)   NOT NULL,
    nombre    VARCHAR(100) NOT NULL,
    PRIMARY KEY (idespecie)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE cliente (
    idcliente                BINARY(16)   NOT NULL,
    finca                    VARCHAR(100) NOT NULL,
    nit                      VARCHAR(20)  NOT NULL,
    contacto                 VARCHAR(15)  NOT NULL,
    email                    VARCHAR(150) NOT NULL,
    representantelegal       VARCHAR(100) NOT NULL,
    correorepresentantelegal VARCHAR(150) NOT NULL,
    documentorepresentante   VARCHAR(15)  NOT NULL,
    idmunicipio              BINARY(16)   NOT NULL,
    direccion                VARCHAR(150) NOT NULL,
    fechainiciocontrato      DATETIME(6)  NOT NULL,
    fechainicioproduccion    DATETIME(6)  NULL,
    idtipocultivo            BINARY(16)   NOT NULL,
    contratovigente          BIT(1)       NOT NULL,
    estado                   BIT(1)       NOT NULL,
    bloqueo_cartera          BIT(1)       NOT NULL,
    PRIMARY KEY (idcliente),
    KEY idx_cliente_idmunicipio (idmunicipio),
    KEY idx_cliente_idtipocultivo (idtipocultivo),
    CONSTRAINT fk_cliente_municipio FOREIGN KEY (idmunicipio) REFERENCES municipio (idmunicipio),
    CONSTRAINT fk_cliente_tipocultivo FOREIGN KEY (idtipocultivo) REFERENCES tipo_cultivo (idtipocultivo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE sede (
    idsede               BINARY(16)   NOT NULL,
    nombresede           VARCHAR(100) NOT NULL,
    idmunicipio          BINARY(16)   NOT NULL,
    direccion            VARCHAR(150) NOT NULL,
    referenciaespecifica VARCHAR(150) NULL,
    nombrecontacto       VARCHAR(100) NOT NULL,
    telefonocontacto     VARCHAR(15)  NOT NULL,
    correocontacto       VARCHAR(150) NOT NULL,
    principal            BIT(1)       NOT NULL,
    idcliente            BINARY(16)   NOT NULL,
    PRIMARY KEY (idsede),
    KEY idx_sede_idmunicipio (idmunicipio),
    KEY idx_sede_idcliente (idcliente),
    CONSTRAINT fk_sede_municipio FOREIGN KEY (idmunicipio) REFERENCES municipio (idmunicipio),
    CONSTRAINT fk_sede_cliente FOREIGN KEY (idcliente) REFERENCES cliente (idcliente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE cepa (
    idcepa          VARCHAR(10)  NOT NULL,
    idespecie       BINARY(16)   NOT NULL,
    blancobiologico VARCHAR(150) NOT NULL,
    estado          BIT(1)       NOT NULL,
    PRIMARY KEY (idcepa),
    KEY idx_cepa_idespecie (idespecie),
    CONSTRAINT fk_cepa_especie FOREIGN KEY (idespecie) REFERENCES especie (idespecie)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
