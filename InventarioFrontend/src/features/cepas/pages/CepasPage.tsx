import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Table } from "../../../core/ui/Table";
import { Badge } from "../../../core/ui/Badge";
import { Modal } from "../../../core/ui/Modal";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { EspecieSelect } from "../../especies/components/EspecieSelect";
import { cepasApi } from "../api/cepasApi";
import type { CepaDTO } from "../../../core/api/types";

export function CepasPage() {
  const { isAdmin } = useAuth();
  const { notifySuccess, notifyError } = useToast();

  const [cepas, setCepas] = useState<CepaDTO[] | null>(null);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [idespecie, setIdespecie] = useState("");
  const [blancobiologico, setBlancobiologico] = useState("");
  const [guardando, setGuardando] = useState(false);
  const [cambiandoEstado, setCambiandoEstado] = useState<string | null>(null);

  const cargar = useCallback(() => {
    cepasApi
      .listar()
      .then(setCepas)
      .catch((err) => notifyError(err, "No se pudieron cargar las cepas"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setGuardando(true);
    try {
      const mensaje = await cepasApi.registrar(idespecie, blancobiologico.trim());
      notifySuccess(mensaje);
      setBlancobiologico("");
      setIdespecie("");
      setModalAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar la cepa");
    } finally {
      setGuardando(false);
    }
  }

  async function toggleEstado(cepa: CepaDTO) {
    setCambiandoEstado(cepa.idcepa);
    try {
      const mensaje = await cepasApi.cambiarEstado(cepa.idcepa, !cepa.estado);
      notifySuccess(mensaje);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo cambiar el estado de la cepa");
    } finally {
      setCambiandoEstado(null);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="Catálogo"
        title="Cepas"
        subtitle="Cada cepa nace activa con un id consecutivo (IH01, IH02…). Inactivarla borra sus asignaciones a clientes."
      />

      <Card>
        <CardHeader
          title="Cepas registradas"
          subtitle={cepas ? `${cepas.length} en total` : undefined}
          actions={isAdmin ? <Button onClick={() => setModalAbierto(true)}>+ Agregar cepa</Button> : null}
        />
        {cepas === null ? (
          <LoadingScreen label="Cargando cepas…" />
        ) : cepas.length === 0 ? (
          <EmptyState title="Aún no hay cepas" description="Registra la primera cepa a partir de una especie ya creada." />
        ) : (
          <Table
            rowKey={(row) => row.idcepa}
            rows={cepas}
            columns={[
              { header: "ID", render: (row) => row.idcepa, mono: true },
              { header: "Especie", render: (row) => <em className="fst-italic">{row.especie?.nombre}</em> },
              { header: "Blanco biológico", render: (row) => row.blancobiologico },
              {
                header: "Estado",
                render: (row) => <Badge tone={row.estado ? "success" : "critical"}>{row.estado ? "Activa" : "Inactiva"}</Badge>,
              },
              {
                header: "",
                render: (row) =>
                  isAdmin ? (
                    <Button
                      variant={row.estado ? "danger" : "secondary"}
                      busy={cambiandoEstado === row.idcepa}
                      onClick={() => toggleEstado(row)}
                      type="button"
                    >
                      {row.estado ? "Inactivar" : "Activar"}
                    </Button>
                  ) : null,
              },
            ]}
          />
        )}
      </Card>

      <Modal open={modalAbierto} title="Registrar cepa" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <EspecieSelect value={idespecie} onChange={setIdespecie} />
          <TextField
            label="Blanco biológico"
            required
            maxLength={150}
            placeholder="Control positivo cepa de referencia ATCC"
            value={blancobiologico}
            onChange={(e) => setBlancobiologico(e.target.value)}
          />
          <Button type="submit" busy={guardando} disabled={!idespecie || blancobiologico.trim().length === 0}>
            Registrar cepa
          </Button>
        </form>
      </Modal>
    </div>
  );
}
