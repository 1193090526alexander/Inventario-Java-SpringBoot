-- La empresa se identifica con un logo subido (imagen, guardada como data
-- URI en base64) en vez de un ícono preestablecido; se quita "icono" y se
-- agrega "logo" con espacio suficiente para el contenido codificado.
ALTER TABLE configuracionempresa
    DROP COLUMN icono,
    ADD COLUMN logo LONGTEXT NULL;
