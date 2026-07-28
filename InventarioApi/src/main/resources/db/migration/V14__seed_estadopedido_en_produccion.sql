-- Cuando una línea de un pedido se agrupa en una producción nueva
-- (RegistrarProduccionUseCaseImpl), ese pedido pasa a este estado.
INSERT INTO estadopedido (idestadopedido, nombre) VALUES
    (UUID_TO_BIN(UUID()), 'EN_PRODUCCION');
