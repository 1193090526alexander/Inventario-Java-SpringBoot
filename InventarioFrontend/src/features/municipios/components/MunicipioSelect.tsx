import { useEffect, useState } from "react";
import { SelectField } from "../../../core/ui/Field";
import { municipiosApi } from "../api/municipiosApi";
import type { MunicipioDTO } from "../../../core/api/types";

interface MunicipioSelectProps {
  value: string;
  onChange: (idmunicipio: string) => void;
  error?: string;
  /** Si se indica, la lista se filtra a los municipios de ese departamento
   * (filtro en el cliente: el backend de /Api/v1/municipio no soporta
   * parámetro de filtro todavía). Sin este prop se muestran todos, igual
   * que antes. */
  idDepartamento?: string;
}

export function MunicipioSelect({ value, onChange, error, idDepartamento }: MunicipioSelectProps) {
  const [municipios, setMunicipios] = useState<MunicipioDTO[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    municipiosApi
      .listar()
      .then(setMunicipios)
      .finally(() => setLoading(false));
  }, []);

  const opciones = idDepartamento ? municipios.filter((m) => m.departamento?.iddepartamento === idDepartamento) : municipios;

  return (
    <SelectField
      label="Municipio"
      required
      error={error}
      hint={loading ? "Cargando municipios…" : idDepartamento && opciones.length === 0 ? "Este departamento no tiene municipios cargados" : undefined}
      disabled={!!idDepartamento && opciones.length === 0}
      value={value}
      onChange={(e) => onChange(e.target.value)}
    >
      <option value="">Selecciona un municipio</option>
      {opciones.map((m) => (
        <option key={m.idmunicipio} value={m.idmunicipio}>
          {m.nombre}
          {!idDepartamento && m.departamento ? ` · ${m.departamento.nombre}` : ""}
        </option>
      ))}
    </SelectField>
  );
}
