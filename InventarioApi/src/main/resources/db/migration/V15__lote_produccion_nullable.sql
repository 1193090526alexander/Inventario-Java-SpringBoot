-- El lote ya no se calcula al registrar la producción (todavía no arranca el
-- proceso físico): se asigna cuando pasa a EN_PROCESO
-- (AvanzarEstadoProduccionUseCaseImpl). Kardex.lote sigue NOT NULL porque
-- el Kardex solo se crea al terminar, cuando el lote ya existe.
ALTER TABLE produccion MODIFY COLUMN lote VARCHAR(20) NULL;
