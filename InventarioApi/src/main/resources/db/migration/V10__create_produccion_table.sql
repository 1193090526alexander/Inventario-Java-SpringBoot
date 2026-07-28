-- idpedido/idcliente quedan nullable a propósito: una producción puede
-- agrupar (pooling) varias líneas de distintos pedidos/clientes bajo el
-- mismo idop; en ese caso la trazabilidad real vive en produccion_detalle ->
-- detallepedido -> pedido, y estas dos columnas solo se llenan cuando toda
-- la orden termina siendo de un único pedido.
CREATE TABLE produccion (
    idop                VARCHAR(9)  NOT NULL,
    lote                VARCHAR(20) NOT NULL,
    idcepa              VARCHAR(10) NOT NULL,
    idpedido            VARCHAR(10) NULL,
    idcliente           BINARY(16)  NULL,
    idestadoproduccion  BINARY(16)  NOT NULL,
    idprofesional       BINARY(16)  NULL,
    fechainicioproceso  DATETIME(6) NULL,
    fechafinproceso     DATETIME(6) NULL,
    idmetodoproduccion  BINARY(16)  NOT NULL,
    PRIMARY KEY (idop),
    KEY idx_produccion_idcepa (idcepa),
    KEY idx_produccion_idpedido (idpedido),
    KEY idx_produccion_idcliente (idcliente),
    KEY idx_produccion_idestadoproduccion (idestadoproduccion),
    KEY idx_produccion_idmetodoproduccion (idmetodoproduccion),
    CONSTRAINT fk_produccion_cepa FOREIGN KEY (idcepa) REFERENCES cepa (idcepa),
    CONSTRAINT fk_produccion_pedido FOREIGN KEY (idpedido) REFERENCES pedido (idpedido),
    CONSTRAINT fk_produccion_cliente FOREIGN KEY (idcliente) REFERENCES cliente (idcliente),
    CONSTRAINT fk_produccion_estadoproduccion FOREIGN KEY (idestadoproduccion) REFERENCES estadoproduccion (idestadoproduccion),
    CONSTRAINT fk_produccion_metodoproduccion FOREIGN KEY (idmetodoproduccion) REFERENCES metodoproduccion (idmetodoproduccion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
