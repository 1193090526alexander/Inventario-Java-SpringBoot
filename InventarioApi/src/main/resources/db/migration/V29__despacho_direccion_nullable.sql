-- La direccion de envio del despacho ya no se captura a mano en el Paso 1
-- (CrearDespachoUseCaseImpl): se copia automaticamente de la Sede del
-- pedido al asignarlo en el Paso 2 (AsignarPedidoADespachoUseCaseImpl). En
-- el momento de crear el despacho todavia no hay pedido/sede de donde
-- tomarla, asi que la columna deja de ser obligatoria.
ALTER TABLE despacho MODIFY COLUMN direcciondireccion VARCHAR(150) NULL;
