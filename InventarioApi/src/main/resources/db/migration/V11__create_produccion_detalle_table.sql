-- iddetalle nullable = cantidad "de relleno" sin pedido asociado, agregada
-- solo para completar el tamaño de lote de la producción.
CREATE TABLE produccion_detalle (
    idproducciondetalle BINARY(16) NOT NULL,
    idop                VARCHAR(9) NOT NULL,
    iddetalle           BINARY(16) NULL,
    cantidad             INT        NOT NULL,
    PRIMARY KEY (idproducciondetalle),
    KEY idx_produccion_detalle_idop (idop),
    KEY idx_produccion_detalle_iddetalle (iddetalle),
    CONSTRAINT fk_produccion_detalle_produccion FOREIGN KEY (idop) REFERENCES produccion (idop),
    CONSTRAINT fk_produccion_detalle_detallepedido FOREIGN KEY (iddetalle) REFERENCES detallepedido (iddetalle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
