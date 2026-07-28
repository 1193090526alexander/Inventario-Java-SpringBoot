-- Datos generales de la empresa para mostrar en la app: nombre, un
-- icono+color simple (sin subir archivos), datos de contacto y una
-- descripción corta. Todo opcional: la fila singleton ya existe (ver
-- V17), así que se agregan como columnas nulas en vez de recrear la tabla.
ALTER TABLE configuracionempresa
    ADD COLUMN nombreempresa VARCHAR(150)  NULL,
    ADD COLUMN icono         VARCHAR(30)   NULL,
    ADD COLUMN color         VARCHAR(9)    NULL,
    ADD COLUMN correo        VARCHAR(150)  NULL,
    ADD COLUMN telefono      VARCHAR(30)   NULL,
    ADD COLUMN direccion     VARCHAR(255)  NULL,
    ADD COLUMN nit           VARCHAR(30)   NULL,
    ADD COLUMN descripcion   VARCHAR(1000) NULL;
