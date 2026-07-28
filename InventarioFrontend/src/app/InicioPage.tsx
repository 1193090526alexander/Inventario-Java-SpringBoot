import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../core/auth/AuthContext";
import { PageHeader } from "../core/ui/PageHeader";
import { Card, CardHeader } from "../core/ui/Card";
import { resolveGrupos } from "./navConfig";
import { empresasApi } from "../features/empresas/api/empresasApi";
import { IconFlask, IconLeaf, IconLayers, IconCheckCircle } from "../core/ui/icons";

const SOBRE_INBACTER = [
  { icon: IconFlask, label: "Investigación", description: "Desarrollo de cepas biológicas en laboratorio." },
  { icon: IconLayers, label: "Cepas y especies", description: "Catálogo de variedades biológicas para cada cultivo." },
  { icon: IconLeaf, label: "Aplicación en campo", description: "Soluciones biológicas para fincas productoras." },
  { icon: IconCheckCircle, label: "Control de calidad", description: "Trazabilidad y verificación de cada lote." },
];

export function InicioPage() {
  const { username, hasRole, isSuperAdmin, idempresa } = useAuth();
  const esCliente = hasRole("CLIENTE");
  const esProduccion = hasRole("PRODUCCION");
  const esCalidad = hasRole("CALIDAD");

  const [modulosHabilitados, setModulosHabilitados] = useState<string[] | null>(null);
  useEffect(() => {
    if (!idempresa) return;
    empresasApi
      .consultarMisModulos()
      .then(setModulosHabilitados)
      .catch(() => setModulosHabilitados([]));
  }, [idempresa]);

  const grupos = resolveGrupos({ isSuperAdmin, esCliente, esProduccion, esCalidad, idempresa, modulosHabilitados });

  return (
    <div>
      <PageHeader
        eyebrow="Inicio"
        title={`Bienvenido${username ? `, ${username}` : ""}`}
        subtitle="Esto es todo a lo que tienes acceso con tu cuenta."
      />

      <Card>
        <CardHeader title="Sobre Inbacter" subtitle="Biotecnología aplicada al agro." />
        <p className="text-secondary mb-4">
          Inbacter produce y gestiona cepas biológicas aplicadas a la producción agrícola de sus clientes,
          desde el desarrollo en laboratorio hasta el despacho a finca.
        </p>
        <div className="row g-3">
          {SOBRE_INBACTER.map((item) => {
            const ItemIcon = item.icon;
            return (
              <div className="col-6 col-md-3" key={item.label}>
                <div className="d-flex flex-column align-items-start gap-2 h-100">
                  <span
                    className="d-inline-flex align-items-center justify-content-center rounded-3 bg-primary-subtle text-primary flex-shrink-0"
                    style={{ width: 40, height: 40 }}
                    aria-hidden="true"
                  >
                    <ItemIcon size={19} />
                  </span>
                  <span className="fw-semibold small">{item.label}</span>
                  <span className="text-secondary small">{item.description}</span>
                </div>
              </div>
            );
          })}
        </div>
      </Card>

      {grupos.map((group) => (
        <Card key={group.label}>
          <CardHeader title={group.label} />
          <div className="row g-3">
            {group.items.map((item) => {
              const ItemIcon = item.icon;
              return (
                <div className="col-12 col-md-6 col-xl-4" key={item.to}>
                  <Link to={item.to} className="nav-card d-flex align-items-start gap-3 p-3 h-100 rounded-4 border text-decoration-none text-body">
                    <span
                      className="d-inline-flex align-items-center justify-content-center rounded-3 bg-primary-subtle text-primary flex-shrink-0"
                      style={{ width: 40, height: 40 }}
                      aria-hidden="true"
                    >
                      <ItemIcon size={19} />
                    </span>
                    <span>
                      <span className="d-block fw-semibold">{item.label}</span>
                      <span className="d-block text-secondary small">{item.description}</span>
                    </span>
                  </Link>
                </div>
              );
            })}
          </div>
        </Card>
      ))}
    </div>
  );
}
