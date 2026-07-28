import { useEffect, useState } from "react";
import { SelectField } from "../../../core/ui/Field";
import { clientesApi } from "../api/clientesApi";
import type { ClienteDTO } from "../../../core/api/types";

interface ClienteSelectProps {
  value: string;
  onChange: (idcliente: string, cliente: ClienteDTO | undefined) => void;
  error?: string;
  required?: boolean;
}

export function ClienteSelect({ value, onChange, error, required = true }: ClienteSelectProps) {
  const [clientes, setClientes] = useState<ClienteDTO[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    clientesApi
      .listar()
      .then(setClientes)
      .finally(() => setLoading(false));
  }, []);

  return (
    <SelectField
      label="Cliente"
      required={required}
      error={error}
      hint={loading ? "Cargando clientes…" : undefined}
      value={value}
      onChange={(e) => {
        const cliente = clientes.find((c) => c.idcliente === e.target.value);
        onChange(e.target.value, cliente);
      }}
    >
      <option value="">Selecciona un cliente</option>
      {clientes.map((c) => (
        <option key={c.idcliente} value={c.idcliente}>
          {c.finca} · NIT {c.nit}
        </option>
      ))}
    </SelectField>
  );
}
