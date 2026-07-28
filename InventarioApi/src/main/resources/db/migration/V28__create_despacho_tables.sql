-- Modulo de Despachos. idespacho es un consecutivo propio del negocio (igual
-- que idpedido/idop), no un UUID: formato DESP{anio}-{consecutivo}, calculado
-- en Java a partir del maximo existente para ese anio (ver
-- CrearDespachoUseCaseImpl.generarSiguienteIdDespacho).
--
-- idpedido queda NULL hasta el Paso 2 del flujo (Agregar pedido): un
-- despacho nace en BORRADOR sin pedido asignado todavia, solo con
-- responsable/fecha estimada/direccion (Paso 1).
--
-- La direccion de envio la teclea el usuario al crear el despacho (Paso 1,
-- antes de tener pedido/cliente) -- no es una copia de la Sede del pedido.
CREATE TABLE despacho (
    idespacho                VARCHAR(15)   NOT NULL,
    idpedido                 VARCHAR(10)   NULL,
    estado                   VARCHAR(20)   NOT NULL,
    fechaestimada            DATETIME(6)   NOT NULL,
    fechareal                DATETIME(6)   NULL,
    cantidadtotalpendiente   INT           NOT NULL DEFAULT 0,
    cantidadtotalconfirmada  INT           NOT NULL DEFAULT 0,
    direcciondireccion       VARCHAR(150)  NOT NULL,
    direccionmunicipio       VARCHAR(150)  NULL,
    direccionreferencia      VARCHAR(150)  NULL,
    direccioncontactonombre  VARCHAR(150)  NULL,
    direccioncontactotelefono VARCHAR(20)  NULL,
    idresponsable            VARCHAR(190)  NOT NULL,
    idvalidador              VARCHAR(190)  NULL,
    idempresatransportadora  BINARY(16)    NULL,
    idsedetransportadora     BINARY(16)    NULL,
    domiciliarionombre       VARCHAR(150)  NULL,
    guiaenvio                VARCHAR(60)   NULL,
    observaciones            VARCHAR(1000) NULL,
    fechacreacion            DATETIME(6)   NOT NULL,
    creadopor                VARCHAR(190)  NOT NULL,
    idempresa                BINARY(16)    NOT NULL,
    PRIMARY KEY (idespacho),
    KEY idx_despacho_idpedido (idpedido),
    KEY idx_despacho_estado (estado),
    KEY idx_despacho_idempresa (idempresa),
    CONSTRAINT fk_despacho_pedido FOREIGN KEY (idpedido) REFERENCES pedido (idpedido),
    CONSTRAINT fk_despacho_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Un producto (linea de detallepedido) del pedido que se esta despachando.
-- cantidadpendiente = cantidadsolicitada - suma(detalledespacholote.cantidadasignada).
CREATE TABLE detalledespacho (
    iddetalledespacho  BINARY(16)   NOT NULL,
    idespacho          VARCHAR(15)  NOT NULL,
    iddetallepedido    BINARY(16)   NOT NULL,
    cantidadsolicitada INT          NOT NULL,
    cantidadpendiente  INT          NOT NULL,
    cantidadconfirmada INT          NOT NULL DEFAULT 0,
    estado             VARCHAR(20)  NOT NULL,
    observaciones      VARCHAR(500) NULL,
    idempresa          BINARY(16)   NOT NULL,
    PRIMARY KEY (iddetalledespacho),
    KEY idx_detalledespacho_idespacho (idespacho),
    KEY idx_detalledespacho_iddetallepedido (iddetallepedido),
    CONSTRAINT fk_detalledespacho_despacho FOREIGN KEY (idespacho) REFERENCES despacho (idespacho),
    CONSTRAINT fk_detalledespacho_detallepedido FOREIGN KEY (iddetallepedido) REFERENCES detallepedido (iddetalle),
    CONSTRAINT fk_detalledespacho_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Reparto de un detalledespacho entre uno o varios lotes de kardex.
-- idespacho queda denormalizado a proposito (evita un join extra al listar
-- todo lo asignado en un despacho).
CREATE TABLE detalledespacholote (
    iddetalledespacholote BINARY(16) NOT NULL,
    idespacho             VARCHAR(15) NOT NULL,
    iddetalledespacho     BINARY(16) NOT NULL,
    idkardex              BINARY(16) NOT NULL,
    cantidadasignada      INT        NOT NULL,
    idempresa             BINARY(16) NOT NULL,
    PRIMARY KEY (iddetalledespacholote),
    KEY idx_detalledespacholote_idespacho (idespacho),
    KEY idx_detalledespacholote_iddetalledespacho (iddetalledespacho),
    KEY idx_detalledespacholote_idkardex (idkardex),
    CONSTRAINT fk_detalledespacholote_despacho FOREIGN KEY (idespacho) REFERENCES despacho (idespacho),
    CONSTRAINT fk_detalledespacholote_detalledespacho FOREIGN KEY (iddetalledespacho) REFERENCES detalledespacho (iddetalledespacho),
    CONSTRAINT fk_detalledespacholote_kardex FOREIGN KEY (idkardex) REFERENCES kardex (idkardex),
    CONSTRAINT fk_detalledespacholote_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Auditoria: una fila por cada cambio de estado del despacho (regla de
-- negocio "todo cambio de estado debe quedar registrado").
CREATE TABLE despachohistorialestado (
    idhistorial    BINARY(16)    NOT NULL,
    idespacho      VARCHAR(15)   NOT NULL,
    estadoanterior VARCHAR(20)   NULL,
    estadonuevo    VARCHAR(20)   NOT NULL,
    usuario        VARCHAR(190)  NOT NULL,
    fecha          DATETIME(6)   NOT NULL,
    observaciones  VARCHAR(1000) NULL,
    idempresa      BINARY(16)    NOT NULL,
    PRIMARY KEY (idhistorial),
    KEY idx_despachohistorial_idespacho (idespacho),
    CONSTRAINT fk_despachohistorial_despacho FOREIGN KEY (idespacho) REFERENCES despacho (idespacho),
    CONSTRAINT fk_despachohistorial_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Empresa transportadora (courier) y sus sedes -- mismo patron 1-N que
-- cliente/sede. ciudad/departamento/pais quedan como texto libre (no FK al
-- catalogo de geografia colombiana de V27): una transportadora nacional
-- puede operar fuera de ese catalogo o a otro nivel de detalle.
CREATE TABLE empresatransportadora (
    idempresatransportadora BINARY(16)   NOT NULL,
    nombre                  VARCHAR(150) NOT NULL,
    nit                     VARCHAR(30)  NOT NULL,
    telefono                VARCHAR(20)  NOT NULL,
    correo                  VARCHAR(150) NULL,
    activa                  BIT(1)       NOT NULL DEFAULT 1,
    idempresa               BINARY(16)   NOT NULL,
    PRIMARY KEY (idempresatransportadora),
    CONSTRAINT uk_empresatransportadora_empresa_nit UNIQUE (idempresa, nit),
    CONSTRAINT fk_empresatransportadora_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE sedetransportadora (
    idsedetransportadora    BINARY(16)   NOT NULL,
    idempresatransportadora BINARY(16)   NOT NULL,
    nombresede              VARCHAR(150) NOT NULL,
    direccion               VARCHAR(150) NOT NULL,
    ciudad                  VARCHAR(100) NOT NULL,
    departamento            VARCHAR(100) NOT NULL,
    pais                    VARCHAR(100) NOT NULL DEFAULT 'Colombia',
    telefono                VARCHAR(20)  NULL,
    personacontacto         VARCHAR(150) NULL,
    activa                  BIT(1)       NOT NULL DEFAULT 1,
    idempresa               BINARY(16)   NOT NULL,
    PRIMARY KEY (idsedetransportadora),
    KEY idx_sedetransportadora_idempresatransportadora (idempresatransportadora),
    CONSTRAINT fk_sedetransportadora_empresatransportadora FOREIGN KEY (idempresatransportadora) REFERENCES empresatransportadora (idempresatransportadora),
    CONSTRAINT fk_sedetransportadora_empresa FOREIGN KEY (idempresa) REFERENCES empresa (idempresa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE despacho
    ADD CONSTRAINT fk_despacho_empresatransportadora FOREIGN KEY (idempresatransportadora) REFERENCES empresatransportadora (idempresatransportadora),
    ADD CONSTRAINT fk_despacho_sedetransportadora FOREIGN KEY (idsedetransportadora) REFERENCES sedetransportadora (idsedetransportadora);
