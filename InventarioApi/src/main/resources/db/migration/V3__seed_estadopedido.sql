-- Estados iniciales del ciclo de vida de un pedido. PENDIENTE es el estado con
-- el que nace todo pedido nuevo (ver RegistrarPedidoUseCaseImpl); los demás se
-- alcanzan a través de PATCH /Api/v1/pedido/{idpedido}/estado.
INSERT INTO estadopedido (idestadopedido, nombre) VALUES
    (UUID_TO_BIN(UUID()), 'PENDIENTE'),
    (UUID_TO_BIN(UUID()), 'EN_PROCESO'),
    (UUID_TO_BIN(UUID()), 'ENVIADO'),
    (UUID_TO_BIN(UUID()), 'ENTREGADO'),
    (UUID_TO_BIN(UUID()), 'CANCELADO');
