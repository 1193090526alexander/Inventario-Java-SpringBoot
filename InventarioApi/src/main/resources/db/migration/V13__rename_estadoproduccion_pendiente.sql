-- El estado inicial de una producción se llama "SIN_INICIAR" (todavía no
-- arranca el proceso físico), no "PENDIENTE". La fila ya existe desde V9;
-- solo se renombra, no se crea una nueva.
UPDATE estadoproduccion SET nombre = 'SIN_INICIAR' WHERE nombre = 'PENDIENTE';
