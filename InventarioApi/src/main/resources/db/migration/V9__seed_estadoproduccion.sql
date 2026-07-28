-- Estados del ciclo de vida de una orden de producción. PENDIENTE es el
-- estado con el que nace toda producción nueva (ver
-- RegistrarProduccionUseCaseImpl); los demás se alcanzan a través de
-- PATCH /Api/v1/produccion/{idop}/estado. Al llegar a TERMINADA se generan
-- automáticamente las filas de Kardex correspondientes.
INSERT INTO estadoproduccion (idestadoproduccion, nombre) VALUES
    (UUID_TO_BIN(UUID()), 'PENDIENTE'),
    (UUID_TO_BIN(UUID()), 'EN_PROCESO'),
    (UUID_TO_BIN(UUID()), 'TERMINADA'),
    (UUID_TO_BIN(UUID()), 'CANCELADA');
