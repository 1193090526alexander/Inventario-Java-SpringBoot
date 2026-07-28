import { useEffect, useState } from "react";
import { SelectField } from "../../../core/ui/Field";
import { departamentosApi } from "../api/departamentosApi";
import type { DepartamentoDTO } from "../../../core/api/types";

interface DepartamentoSelectProps {
  value: string;
  onChange: (iddepartamento: string) => void;
  error?: string;
}

export function DepartamentoSelect({ value, onChange, error }: DepartamentoSelectProps) {
  const [departamentos, setDepartamentos] = useState<DepartamentoDTO[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    departamentosApi
      .listar()
      .then((lista) => setDepartamentos(lista.slice().sort((a, b) => a.nombre.localeCompare(b.nombre))))
      .finally(() => setLoading(false));
  }, []);

  return (
    <SelectField
      label="Departamento"
      required
      error={error}
      hint={loading ? "Cargando departamentos…" : undefined}
      value={value}
      onChange={(e) => onChange(e.target.value)}
    >
      <option value="">Selecciona un departamento</option>
      {departamentos.map((d) => (
        <option key={d.iddepartamento} value={d.iddepartamento}>
          {d.nombre}
        </option>
      ))}
    </SelectField>
  );
}
