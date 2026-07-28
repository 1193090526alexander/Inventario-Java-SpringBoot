-- idestadoprocesoproduccion queda null hasta que arranca la producción (se
-- elige junto con el botón "Iniciar producción"). enviadoacalidad/
-- fechaenviocalidad registran la acción de "Enviar a calidad": no es un
-- estado más de la producción, solo una notificación con su fecha.
-- lote se ensancha porque el nuevo formato agrega la convención de la fase
-- (L-{convencion}-H{cepa}-{año}-{consecutivo}) y ya no entra en VARCHAR(20).
ALTER TABLE produccion
    MODIFY COLUMN lote VARCHAR(40) NULL,
    ADD COLUMN idestadoprocesoproduccion BINARY(16) NULL,
    ADD COLUMN enviadoacalidad BIT(1) NOT NULL DEFAULT 0,
    ADD COLUMN fechaenviocalidad DATETIME(6) NULL;

ALTER TABLE produccion
    ADD CONSTRAINT fk_produccion_estadoprocesoproduccion
    FOREIGN KEY (idestadoprocesoproduccion) REFERENCES estadoprocesoproduccion (id);

ALTER TABLE kardex MODIFY COLUMN lote VARCHAR(40) NOT NULL;
