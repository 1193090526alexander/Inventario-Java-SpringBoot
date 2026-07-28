import { useEffect, useState } from "react";
import { SelectField } from "../../../core/ui/Field";
import { tipoCultivoApi } from "../api/tipoCultivoApi";
import type { TipoCultivoDTO } from "../../../core/api/types";

interface TipoCultivoSelectProps {
  value: string;
  onChange: (idtipocultivo: string) => void;
}

export function TipoCultivoSelect({ value, onChange }: TipoCultivoSelectProps) {
  const [tipos, setTipos] = useState<TipoCultivoDTO[]>([]);

  useEffect(() => {
    tipoCultivoApi.listar().then(setTipos).catch(() => undefined);
  }, []);

  return (
    <SelectField label="Tipo de cultivo" required value={value} onChange={(e) => onChange(e.target.value)}>
      <option value="">Selecciona un tipo de cultivo</option>
      {tipos.map((t) => (
        <option key={t.idtipocultivo} value={t.idtipocultivo}>
          {t.tipo}
        </option>
      ))}
    </SelectField>
  );
}
