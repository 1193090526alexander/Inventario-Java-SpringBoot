-- iddetalle nullable = stock disponible sin reservar todavía a ningún
-- pedido. tipokardex: DISPONIBLE | RESERVADO | DESPACHADO | VENCIDO (ver
-- enum TipoKardex, persistido como string).
CREATE TABLE kardex (
    idkardex           BINARY(16)  NOT NULL,
    lote               VARCHAR(20) NOT NULL,
    idop               VARCHAR(9)  NOT NULL,
    iddetalle          BINARY(16)  NULL,
    cantidad           INT         NOT NULL,
    tipokardex         VARCHAR(20) NOT NULL,
    fechavencimiento   DATETIME(6) NOT NULL,
    fechamaximadespacho DATETIME(6) NULL,
    PRIMARY KEY (idkardex),
    KEY idx_kardex_idop (idop),
    KEY idx_kardex_iddetalle (iddetalle),
    KEY idx_kardex_tipokardex (tipokardex),
    CONSTRAINT fk_kardex_produccion FOREIGN KEY (idop) REFERENCES produccion (idop),
    CONSTRAINT fk_kardex_detallepedido FOREIGN KEY (iddetalle) REFERENCES detallepedido (iddetalle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
