import { useState } from "react";
import logoHexora from "../../../assets/logo-hexora.png";
import { IconCheckCircle, IconFacebook, IconFlask, IconInstagram, IconLeaf, IconMenu, IconPin, IconWhatsapp } from "../../../core/ui/icons";
import styles from "./LandingPage.module.css";

const PILARES = [
  {
    icon: IconLeaf,
    title: "Cepas certificadas",
    text: "Catálogo de especies y cepas con trazabilidad completa, listas para cada tipo de cultivo.",
  },
  {
    icon: IconFlask,
    title: "Producción controlada",
    text: "Cada lote sigue un método de producción definido, con seguimiento desde la orden hasta el kardex.",
  },
  {
    icon: IconCheckCircle,
    title: "Calidad garantizada",
    text: "Ningún lote llega al cliente sin pasar por análisis y evaluación de calidad.",
  },
];

const REDES = [
  { icon: IconFacebook, label: "Facebook", href: "#" },
  { icon: IconInstagram, label: "Instagram", href: "#" },
  { icon: IconWhatsapp, label: "WhatsApp", href: "#" },
];

interface LandingPageProps {
  onIngresar: () => void;
}

export function LandingPage({ onIngresar }: LandingPageProps) {
  const [menuAbierto, setMenuAbierto] = useState(false);

  return (
    <div className={styles.page}>
      <header className={styles.navbar}>
        <a href="#inicio" className={styles.brand}>
          <img src={logoHexora} alt="Hexora ERP" className={styles.brandLogo} />
        </a>

        <nav className={styles.navLinks}>
          <a className={styles.navLink} href="#inicio">
            Inicio
          </a>
          <a className={styles.navLink} href="#quienes-somos">
            Quiénes somos
          </a>
          <a className={styles.navLink} href="#contacto">
            Contacto
          </a>
        </nav>

        <div className={styles.navActions}>
          <button type="button" className={styles.btnPrimary} onClick={onIngresar}>
            Iniciar sesión
          </button>
        </div>

        <button
          type="button"
          className={`${styles.menuToggle} btn btn-link p-2`}
          aria-label={menuAbierto ? "Cerrar menú" : "Abrir menú"}
          aria-expanded={menuAbierto}
          onClick={() => setMenuAbierto((v) => !v)}
        >
          <IconMenu size={20} />
        </button>
      </header>

      {menuAbierto ? (
        <nav className={styles.mobileMenu}>
          <a className={styles.navLink} href="#inicio" onClick={() => setMenuAbierto(false)}>
            Inicio
          </a>
          <a className={styles.navLink} href="#quienes-somos" onClick={() => setMenuAbierto(false)}>
            Quiénes somos
          </a>
          <a className={styles.navLink} href="#contacto" onClick={() => setMenuAbierto(false)}>
            Contacto
          </a>
        </nav>
      ) : null}

      <section id="inicio" className={styles.hero}>
        <div className={styles.heroInner}>
          <div>
            <span className={styles.eyebrow}>Inventario &amp; trazabilidad</span>
            <h1 className={styles.heroTitle}>Gestiona cepas, pedidos y producción en un solo lugar</h1>
            <p className={styles.heroSubtitle}>
              HEXORA acompaña a fincas y clientes en todo el ciclo: desde el pedido de una cepa hasta su producción,
              control de calidad y entrega.
            </p>
            <div className={styles.heroActions}>
              <button type="button" className={styles.btnPrimary} onClick={onIngresar}>
                Iniciar sesión
              </button>
              <a className={styles.btnGhost} href="#quienes-somos">
                Conocer más
              </a>
            </div>
          </div>

          <div className={styles.heroArt} aria-hidden="true">
            <IconLeaf size={120} />
          </div>
        </div>
      </section>

      <section id="quienes-somos" className={`${styles.section} ${styles.sectionAlt}`}>
        <div className={styles.sectionInner}>
          <div className={styles.sectionHeading}>
            <p className={styles.sectionEyebrow}>Quiénes somos</p>
            <h2 className={styles.sectionTitle}>Especialistas en cepas y producción biológica</h2>
            <p className={styles.sectionText}>
              Somos una empresa dedicada al desarrollo, producción y distribución de cepas biológicas para el sector
              agrícola. Trabajamos junto a fincas y clientes para asegurar que cada pedido cumpla con los más altos
              estándares de calidad, desde la selección de la especie hasta la entrega final.
            </p>
          </div>

          <div className={styles.pillarGrid}>
            {PILARES.map((pilar) => {
              const Icon = pilar.icon;
              return (
                <div className={styles.pillarCard} key={pilar.title}>
                  <span className={styles.pillarIcon}>
                    <Icon size={22} />
                  </span>
                  <h3 className={styles.pillarTitle}>{pilar.title}</h3>
                  <p className={styles.pillarText}>{pilar.text}</p>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      <footer id="contacto" className={styles.footer}>
        <div className={styles.footerInner}>
          <div>
            <div className={styles.footerBrand}>
              <img src={logoHexora} alt="Hexora ERP" />
            </div>
            <p className={styles.footerText}>
              Cepas, producción y control de calidad para el sector agrícola, con trazabilidad de principio a fin.
            </p>
            <div className={styles.socialRow}>
              {REDES.map((red) => {
                const Icon = red.icon;
                return (
                  <a key={red.label} href={red.href} className={styles.socialLink} aria-label={red.label} target="_blank" rel="noreferrer">
                    <Icon size={18} />
                  </a>
                );
              })}
            </div>
          </div>

          <div>
            <p className={styles.footerColTitle}>Navegación</p>
            <div className={styles.footerLinks}>
              <a href="#inicio">Inicio</a>
              <a href="#quienes-somos">Quiénes somos</a>
              <a href="#contacto">Contacto</a>
            </div>
          </div>

          <div>
            <p className={styles.footerColTitle}>Contacto</p>
            <p className={styles.footerContact}>
              <IconPin size={16} />
              <span>Colombia</span>
            </p>
          </div>
        </div>

        <div className={styles.footerBottom}>
          <span>© {new Date().getFullYear()} HEXORA. Todos los derechos reservados.</span>
        </div>
      </footer>
    </div>
  );
}
