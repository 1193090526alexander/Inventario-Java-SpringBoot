-- Configuración global de la empresa: por ahora solo la cantidad de litros
-- estándar que se procesan (parámetro de referencia, no ligado a un método
-- ni a una producción puntual). Es una tabla singleton: una sola fila con
-- id fijo = 1 (ver ConfiguracionEmpresaRepository).
CREATE TABLE configuracionempresa (
    id            INT NOT NULL,
    litrosporlote INT NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO configuracionempresa (id, litrosporlote) VALUES (1, 0);
