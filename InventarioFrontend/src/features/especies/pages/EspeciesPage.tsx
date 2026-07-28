import { useCallback, useEffect, useState } from "react";
import { PageHeader } from "../../../core/ui/PageHeader";
import { Card, CardHeader } from "../../../core/ui/Card";
import { Button } from "../../../core/ui/Button";
import { TextField } from "../../../core/ui/Field";
import { Table } from "../../../core/ui/Table";
import { Modal } from "../../../core/ui/Modal";
import { EmptyState } from "../../../core/ui/EmptyState";
import { LoadingScreen } from "../../../core/ui/LoadingScreen";
import { useToast } from "../../../core/ui/ToastProvider";
import { useAuth } from "../../../core/auth/AuthContext";
import { especiesApi } from "../api/especiesApi";
import type { EspecieDTO } from "../../../core/api/types";

export function EspeciesPage() {
  const { isAdmin } = useAuth();
  const { notifySuccess, notifyError } = useToast();

  const [especies, setEspecies] = useState<EspecieDTO[] | null>(null);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [nombre, setNombre] = useState("");
  const [guardando, setGuardando] = useState(false);

  const cargar = useCallback(() => {
    especiesApi
      .listar()
      .then(setEspecies)
      .catch((err) => notifyError(err, "No se pudieron cargar las especies"));
  }, [notifyError]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setGuardando(true);
    try {
      const mensaje = await especiesApi.registrar(nombre.trim());
      notifySuccess(mensaje);
      setNombre("");
      setModalAbierto(false);
      cargar();
    } catch (err) {
      notifyError(err, "No se pudo registrar la especie");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="Catálogo"
        title="Especies"
        subtitle="El catálogo base de especies biológicas. Cada cepa pertenece a una de estas especies."
      />

      <Card>
        <CardHeader
          title="Especies registradas"
          subtitle={especies ? `${especies.length} en total` : undefined}
          actions={isAdmin ? <Button onClick={() => setModalAbierto(true)}>+ Agregar especie</Button> : null}
        />
        {especies === null ? (
          <LoadingScreen label="Cargando especies…" />
        ) : especies.length === 0 ? (
          <EmptyState title="Aún no hay especies" description="Registra la primera especie para poder crear cepas." />
        ) : (
          <Table
            rowKey={(row) => row.idespecie}
            rows={especies}
            columns={[{ header: "Nombre", render: (row) => <em className="fst-italic">{row.nombre}</em> }]}
          />
        )}
      </Card>

      <Modal open={modalAbierto} title="Registrar especie" onClose={() => setModalAbierto(false)}>
        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
          <TextField
            label="Nombre científico"
            required
            minLength={2}
            maxLength={100}
            placeholder="Trichoderma harzianum"
            hint="El nombre debe ser único."
            value={nombre}
            onChange={(e) => setNombre(e.target.value)}
          />
          <Button type="submit" busy={guardando} disabled={nombre.trim().length < 2}>
            Registrar especie
          </Button>
        </form>
      </Modal>
    </div>
  );
}
