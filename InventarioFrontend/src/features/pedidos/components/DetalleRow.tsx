import { SelectField, TextField } from "../../../core/ui/Field";
import type { CepaDTO } from "../../../core/api/types";

interface DetalleRowProps {
  idcepa: string;
  cantidad: number;
  opciones: CepaDTO[];
  onChangeCepa: (idcepa: string) => void;
  onChangeCantidad: (cantidad: number) => void;
  onRemove: () => void;
  removable: boolean;
  max?: number | null;
}

export function DetalleRow({ idcepa, cantidad, opciones, onChangeCepa, onChangeCantidad, onRemove, removable, max }: DetalleRowProps) {
  const excedeMaximo = Boolean(max) && cantidad > (max as number);
  return (
    <div className="row g-2 align-items-end">
      <div className="col-12 col-sm-8">
        <SelectField label="Cepa" value={idcepa} onChange={(e) => onChangeCepa(e.target.value)}>
          <option value="">Selecciona una cepa asignada</option>
          {opciones.map((c) => (
            <option key={c.idcepa} value={c.idcepa}>
              {c.idcepa} · {c.especie?.nombre}
            </option>
          ))}
        </SelectField>
      </div>
      <div className="col-8 col-sm-3">
        <TextField
          label="Cantidad"
          type="number"
          min={1}
          max={max ?? undefined}
          value={cantidad}
          onChange={(e) => onChangeCantidad(Number(e.target.value))}
          error={excedeMaximo ? `Máximo ${max} por línea` : undefined}
        />
      </div>
      <div className="col-4 col-sm-1">
        <button
          type="button"
          className="btn btn-outline-secondary w-100"
          onClick={onRemove}
          disabled={!removable}
          title="Quitar línea"
        >
          ×
        </button>
      </div>
    </div>
  );
}
