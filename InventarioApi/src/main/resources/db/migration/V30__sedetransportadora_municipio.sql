-- ciudad/departamento/pais eran texto libre; se reemplazan por una FK real
-- al catalogo de geografia ya sembrado (V27), igual que ya hace sede
-- (cliente) con su columna idmunicipio -- mismo patron, mismo catalogo.
ALTER TABLE sedetransportadora ADD COLUMN idmunicipio BINARY(16) NULL;

-- Backfill best-effort para filas que ya existan: empareja por nombre de
-- municipio + nombre de departamento (la coleccion utf8mb4_0900_ai_ci ya es
-- insensible a tildes/mayusculas). Si algo no matchea, el ALTER NOT NULL de
-- abajo falla a proposito -- mejor eso que dejar una sede sin ubicacion real.
UPDATE sedetransportadora st
JOIN municipio m ON m.nombre = st.ciudad
JOIN departamento d ON d.iddepartamento = m.iddepartamento AND d.nombre = st.departamento
SET st.idmunicipio = m.idmunicipio;

ALTER TABLE sedetransportadora MODIFY COLUMN idmunicipio BINARY(16) NOT NULL;
ALTER TABLE sedetransportadora ADD CONSTRAINT fk_sedetransportadora_municipio FOREIGN KEY (idmunicipio) REFERENCES municipio (idmunicipio);

ALTER TABLE sedetransportadora
    DROP COLUMN ciudad,
    DROP COLUMN departamento,
    DROP COLUMN pais;
