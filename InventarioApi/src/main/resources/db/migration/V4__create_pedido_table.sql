CREATE TABLE pedido (
    idpedido         VARCHAR(10) NOT NULL,
    idcliente        BINARY(16)  NOT NULL,
    fechasolicitud   DATETIME(6) NOT NULL,
    idsede           BINARY(16)  NOT NULL,
    fechaenvio       DATETIME(6) NOT NULL,
    idestadopedido   BINARY(16)  NOT NULL,
    pedidoanticipado BIT(1)      NOT NULL,
    enviosparciales  BIT(1)      NOT NULL,
    PRIMARY KEY (idpedido),
    KEY idx_pedido_idcliente (idcliente),
    KEY idx_pedido_idsede (idsede),
    KEY idx_pedido_idestadopedido (idestadopedido),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (idcliente) REFERENCES cliente (idcliente),
    CONSTRAINT fk_pedido_sede FOREIGN KEY (idsede) REFERENCES sede (idsede),
    CONSTRAINT fk_pedido_estadopedido FOREIGN KEY (idestadopedido) REFERENCES estadopedido (idestadopedido)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
