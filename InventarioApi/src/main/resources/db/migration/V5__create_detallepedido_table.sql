-- Un mismo pedido no puede repetir la misma cepa (uk_detallepedido_pedido_cepa);
-- una cepa sí puede aparecer en muchos pedidos distintos.
CREATE TABLE detallepedido (
    iddetalle BINARY(16)  NOT NULL,
    idpedido  VARCHAR(10) NOT NULL,
    idcepa    VARCHAR(10) NOT NULL,
    cantidad  INT         NOT NULL,
    PRIMARY KEY (iddetalle),
    UNIQUE KEY uk_detallepedido_pedido_cepa (idpedido, idcepa),
    KEY idx_detallepedido_idcepa (idcepa),
    CONSTRAINT fk_detallepedido_pedido FOREIGN KEY (idpedido) REFERENCES pedido (idpedido),
    CONSTRAINT fk_detallepedido_cepa FOREIGN KEY (idcepa) REFERENCES cepa (idcepa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
