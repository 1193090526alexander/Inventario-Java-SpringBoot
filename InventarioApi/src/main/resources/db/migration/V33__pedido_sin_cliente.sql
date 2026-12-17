-- Un pedido ahora puede existir sin cliente: una "reserva interna" de
-- inventario hecha por un empleado (idempleado, id de Keycloak, mismo
-- patrón que produccion.idprofesional — no hay tabla local de empleados)
-- en vez de un cliente + sede. Exactamente uno de los dos (idcliente o
-- idempleado) debe quedar lleno; lo valida PedidoValidator, no la BD.
ALTER TABLE pedido MODIFY idcliente BINARY(16) NULL;
ALTER TABLE pedido MODIFY idsede BINARY(16) NULL;
ALTER TABLE pedido ADD COLUMN idempleado BINARY(16) NULL;
