import { useEffect, useRef, useState } from "react";
import { Link, NavLink, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../core/auth/AuthContext";
import { IconBell, IconChevron, IconMenu } from "../core/ui/icons";
import { resolveGrupos } from "./navConfig";
import { applyBrandColor, onBrandingChanged } from "../core/branding";
import { configuracionEmpresaApi } from "../features/demanda/api/configuracionEmpresaApi";
import { empresasApi } from "../features/empresas/api/empresasApi";

const SIDEBAR_ANCHO = 248;
const TOPBAR_ALTO = 52;

function NotificationBell() {
  const [abierto, setAbierto] = useState(false);
  const contenedorRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!abierto) return;
    function onClickFuera(e: MouseEvent) {
      if (contenedorRef.current && !contenedorRef.current.contains(e.target as Node)) {
        setAbierto(false);
      }
    }
    document.addEventListener("mousedown", onClickFuera);
    return () => document.removeEventListener("mousedown", onClickFuera);
  }, [abierto]);

  return (
    <div className="position-relative" ref={contenedorRef}>
      <button
        type="button"
        className="btn btn-link p-2"
        aria-label="Notificaciones"
        aria-expanded={abierto}
        onClick={() => setAbierto((v) => !v)}
      >
        <IconBell size={19} />
      </button>
      {abierto ? (
        <div
          className="position-absolute end-0 text-body rounded-3 p-3"
          style={{ zIndex: 20, minWidth: 240, background: "var(--surface)", boxShadow: "var(--shadow-lg)" }}
        >
          <p className="fw-semibold small mb-1">Notificaciones</p>
          <p className="text-secondary small mb-0">No tienes notificaciones por el momento.</p>
        </div>
      ) : null}
    </div>
  );
}

export function AppLayout() {
  const { username, isAdmin, isSuperAdmin, roles, logout, hasRole, idempresa } = useAuth();
  const { pathname } = useLocation();
  const esCliente = hasRole("CLIENTE");
  const esProduccion = hasRole("PRODUCCION");
  const esCalidad = hasRole("CALIDAD");

  const [modulosHabilitados, setModulosHabilitados] = useState<string[] | null>(null);
  const grupos = resolveGrupos({ isSuperAdmin, esCliente, esProduccion, esCalidad, idempresa, modulosHabilitados });

  const [openGroups, setOpenGroups] = useState<Set<string>>(
    () => new Set(grupos.filter((g) => g.items.some((item) => pathname.startsWith(item.to))).map((g) => g.label)),
  );

  const [sidebarAbierto, setSidebarAbierto] = useState(() => localStorage.getItem("sidebarAbierto") !== "false");
  const [logoEmpresa, setLogoEmpresa] = useState<string | null>(null);

  useEffect(() => {
    localStorage.setItem("sidebarAbierto", String(sidebarAbierto));
  }, [sidebarAbierto]);

  useEffect(() => {
    if (!idempresa) return;
    empresasApi
      .consultarMisModulos()
      .then(setModulosHabilitados)
      .catch(() => setModulosHabilitados([]));
  }, [idempresa]);

  useEffect(() => {
    function cargarBranding() {
      configuracionEmpresaApi
        .consultar()
        .then((config) => {
          applyBrandColor(config.color);
          setLogoEmpresa(config.logo);
        })
        .catch(() => undefined);
    }
    cargarBranding();
    return onBrandingChanged(cargarBranding);
  }, []);

  function toggleGroup(label: string) {
    setOpenGroups((prev) => {
      const next = new Set(prev);
      if (next.has(label)) next.delete(label);
      else next.add(label);
      return next;
    });
  }

  return (
    <div className="d-flex flex-column min-vh-100">
      {/* Barra superior en superficie neutra: el color de marca queda
          reservado para el estado y la acción principal, no para el marco. */}
      <header
        className="d-flex align-items-center gap-2 px-2 px-lg-3 sticky-top"
        style={{
          height: TOPBAR_ALTO,
          flex: "none",
          zIndex: 11,
          background: "var(--surface)",
          borderBottom: "1px solid var(--border)",
        }}
      >
        <button
          type="button"
          className="btn btn-link p-2"
          aria-label={sidebarAbierto ? "Ocultar menú" : "Mostrar menú"}
          aria-expanded={sidebarAbierto}
          onClick={() => setSidebarAbierto((v) => !v)}
        >
          <IconMenu size={18} />
        </button>
        <Link to="/" className="text-decoration-none d-inline-flex align-items-center gap-2">
          <span aria-hidden="true" style={{ width: 9, height: 9, borderRadius: 2, background: "var(--accent)" }} />
          <span style={{ color: "var(--text)", fontFamily: "var(--font-ui)", fontWeight: 600, fontSize: "0.875rem", letterSpacing: "0.16em" }}>
            HEXORA
          </span>
        </Link>
        <div className="flex-grow-1" />
        <NotificationBell />
      </header>

      <div className="d-flex flex-grow-1">
        <aside
          className="d-flex flex-column"
          style={{
            width: sidebarAbierto ? SIDEBAR_ANCHO : 0,
            padding: sidebarAbierto ? "1rem" : 0,
            background: "var(--bg)",
            borderRight: sidebarAbierto ? "1px solid var(--border)" : "none",
            overflow: "hidden",
            flex: "none",
            position: "sticky",
            top: TOPBAR_ALTO,
            height: `calc(100vh - ${TOPBAR_ALTO}px)`,
            zIndex: 10,
            transition: "width 0.2s ease, padding 0.2s ease",
          }}
        >
          <div className="d-flex align-items-center mb-3 px-1" style={{ width: SIDEBAR_ANCHO - 32 }}>
            <Link to="/" className="d-inline-flex" aria-label="Ir a inicio">
              {logoEmpresa ? (
                <img src={logoEmpresa} alt="Logo de la empresa" style={{ height: 72, maxWidth: "100%", width: "auto", objectFit: "contain" }} />
              ) : (
                <span style={{ color: "var(--text)", fontFamily: "var(--font-ui)", fontWeight: 600, fontSize: "1.25rem", letterSpacing: "0.12em" }}>
                  HEXORA
                </span>
              )}
            </Link>
          </div>

          <nav className="d-flex flex-column gap-1 flex-grow-1 overflow-auto sidebar-nav-scroll" style={{ width: SIDEBAR_ANCHO - 32 }}>
          {grupos.map((group) => {
            const soloGrupo = grupos.length === 1;
            const abierto = soloGrupo || openGroups.has(group.label);
            const GroupIcon = group.icon;

            return (
              <div key={group.label}>
                {soloGrupo ? (
                  <p className="label-tecnica px-2 mb-1">{group.label}</p>
                ) : (
                  <button
                    type="button"
                    onClick={() => toggleGroup(group.label)}
                    aria-expanded={abierto}
                    className="btn d-flex align-items-center gap-2 w-100 text-start px-2 py-2 fw-semibold"
                    style={{ fontSize: "0.8125rem", color: "var(--text)" }}
                  >
                    <GroupIcon size={15} style={{ color: "var(--text-faint)" }} />
                    <span className="flex-grow-1">{group.label}</span>
                    <IconChevron
                      size={14}
                      className="text-body-tertiary"
                      style={{ transform: abierto ? "rotate(90deg)" : "rotate(0deg)", transition: "transform 0.18s ease" }}
                    />
                  </button>
                )}

                <div
                  style={{
                    display: "grid",
                    gridTemplateRows: abierto ? "1fr" : "0fr",
                    transition: "grid-template-rows 0.18s ease",
                  }}
                >
                  <div style={{ overflow: "hidden" }}>
                    <div className="nav nav-pills flex-column py-1" style={{ gap: 2 }}>
                      {group.items.map((item) => {
                        const ItemIcon = item.icon;
                        return (
                          <NavLink
                            key={item.to}
                            to={item.to}
                            className={({ isActive }) =>
                              ["nav-link d-flex align-items-center gap-2 text-start py-2", isActive ? "active" : ""].join(" ")
                            }
                            style={{ paddingInline: "0.75rem" }}
                          >
                            {ItemIcon ? <ItemIcon size={15} className="nav-icon" /> : null}
                            {item.label}
                          </NavLink>
                        );
                      })}
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </nav>

        <div
          className="d-flex align-items-center justify-content-between gap-2 pt-3 mt-2"
          style={{ width: SIDEBAR_ANCHO - 32, borderTop: "1px solid var(--border)" }}
        >
          <div style={{ minWidth: 0 }}>
            <p className="fw-semibold small mb-0 text-truncate">{username ?? "Sesión activa"}</p>
            <p className="label-tecnica mb-0">
              {isSuperAdmin
                ? "SUPERADMIN"
                : isAdmin
                  ? "ADMIN"
                  : esProduccion
                    ? "PRODUCCION"
                    : esCalidad
                      ? "CALIDAD"
                      : roles.includes("USUARIO")
                        ? "USUARIO"
                        : esCliente
                          ? "CLIENTE"
                          : "Sin rol"}
            </p>
          </div>
          <button className="btn btn-sm btn-outline-secondary" onClick={logout} type="button">
            Salir
          </button>
        </div>
        </aside>

        <main className="flex-grow-1 p-3 p-md-4" style={{ minWidth: 0 }}>
          <Outlet />
        </main>
      </div>
    </div>
  );
}
