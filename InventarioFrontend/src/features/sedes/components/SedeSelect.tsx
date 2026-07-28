import { SelectField } from "../../../core/ui/Field";
import type { SedeDTO } from "../../../core/api/types";

interface SedeSelectProps {
  sedes: SedeDTO[];
  value: string;
  onChange: (idsede: string) => void;
  disabled?: boolean;
}

export function SedeSelect({ sedes, value, onChange, disabled }: SedeSelectProps) {
  return (
    <SelectField
      label="Sede de destino"
      required
      disabled={disabled}
      hint={sedes.length === 0 ? "Este cliente no tiene sedes" : undefined}
      value={value}
      onChange={(e) => onChange(e.target.value)}
    >
      <option value="">Selecciona una sede</option>
      {sedes.map((s) => (
        <option key={s.idsede} value={s.idsede}>
          {s.nombresede}
          {s.principal ? " (principal)" : ""}
        </option>
      ))}
    </SelectField>
  );
}
