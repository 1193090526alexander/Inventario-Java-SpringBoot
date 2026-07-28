import { useEffect, useState } from "react";
import { SelectField } from "../../../core/ui/Field";
import { especiesApi } from "../api/especiesApi";
import type { EspecieDTO } from "../../../core/api/types";

interface EspecieSelectProps {
  value: string;
  onChange: (idespecie: string) => void;
  error?: string;
  required?: boolean;
}

export function EspecieSelect({ value, onChange, error, required = true }: EspecieSelectProps) {
  const [especies, setEspecies] = useState<EspecieDTO[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    especiesApi
      .listar()
      .then(setEspecies)
      .finally(() => setLoading(false));
  }, []);

  return (
    <SelectField
      label="Especie"
      required={required}
      error={error}
      hint={loading ? "Cargando especies…" : especies.length === 0 ? "Registra primero una especie" : undefined}
      value={value}
      onChange={(e) => onChange(e.target.value)}
    >
      <option value="">Selecciona una especie</option>
      {especies.map((e) => (
        <option key={e.idespecie} value={e.idespecie}>
          {e.nombre}
        </option>
      ))}
    </SelectField>
  );
}
