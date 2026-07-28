-- El método de producción ya no se asigna al crear la producción desde
-- Demanda: se elige junto con la fase de proceso al "Iniciar producción"
-- (ver AvanzarEstadoProduccionUseCaseImpl), así que queda nulo hasta ese momento.
ALTER TABLE produccion MODIFY COLUMN idmetodoproduccion VARCHAR(10) NULL;
