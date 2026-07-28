function hexToHsl(hex: string): [number, number, number] {
  const r = parseInt(hex.slice(1, 3), 16) / 255;
  const g = parseInt(hex.slice(3, 5), 16) / 255;
  const b = parseInt(hex.slice(5, 7), 16) / 255;
  const max = Math.max(r, g, b);
  const min = Math.min(r, g, b);
  let h = 0;
  let s = 0;
  const l = (max + min) / 2;
  if (max !== min) {
    const d = max - min;
    s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
    switch (max) {
      case r:
        h = (g - b) / d + (g < b ? 6 : 0);
        break;
      case g:
        h = (b - r) / d + 2;
        break;
      default:
        h = (r - g) / d + 4;
    }
    h /= 6;
  }
  return [h * 360, s * 100, l * 100];
}

function hslToHex(h: number, s: number, l: number): string {
  const sNorm = s / 100;
  const lNorm = l / 100;
  const k = (n: number) => (n + h / 30) % 12;
  const a = sNorm * Math.min(lNorm, 1 - lNorm);
  const f = (n: number) => lNorm - a * Math.max(-1, Math.min(k(n) - 3, Math.min(9 - k(n), 1)));
  const toHex = (x: number) =>
    Math.round(255 * x)
      .toString(16)
      .padStart(2, "0");
  return `#${toHex(f(0))}${toHex(f(8))}${toHex(f(4))}`;
}

function clamp(n: number, min: number, max: number) {
  return Math.min(max, Math.max(min, n));
}

/** Deriva las variantes (oscuro, claro, suave, borde, contraste) del color
 * de marca configurado por la empresa y las inyecta como custom properties
 * en <html>, que ya son las que consumen theme.css/bootstrap-overrides.css
 * (--accent, --accent-strong, etc.) para pintar botones, pills activos y
 * badges. No toca el login, que solo se monta fuera de AppLayout. */
export function applyBrandColor(hex: string | null | undefined) {
  if (!hex || !/^#[0-9a-fA-F]{6}$/.test(hex)) return;
  const [h, s, l] = hexToHsl(hex);
  const strong = hslToHex(h, s, clamp(l - 14, 8, 90));
  const light = hslToHex(h, s, clamp(l + 12, 10, 92));
  const soft = hslToHex(h, clamp(s, 25, 60), clamp(l + 38, 80, 96));
  const borderSubtle = hslToHex(h, clamp(s, 20, 55), clamp(l + 28, 70, 92));
  const contrast = l > 65 ? "#211f2e" : "#ffffff";

  const root = document.documentElement.style;
  root.setProperty("--accent", hex);
  root.setProperty("--accent-strong", strong);
  root.setProperty("--accent-light", light);
  root.setProperty("--accent-soft", soft);
  root.setProperty("--accent-border-subtle", borderSubtle);
  root.setProperty("--accent-contrast", contrast);
}

/** Quita las variables de marca aplicadas por applyBrandColor, para que
 * theme.css vuelva a mandar (paleta violeta por defecto). Se llama al
 * cerrar sesión: sin esto, el logo/color de la empresa anterior se queda
 * pegado en el navegador hasta un F5, incluso al entrar con una cuenta de
 * otra empresa (o una que no puede cargar su propia configuración). */
export function resetBrandColor() {
  const root = document.documentElement.style;
  root.removeProperty("--accent");
  root.removeProperty("--accent-strong");
  root.removeProperty("--accent-light");
  root.removeProperty("--accent-soft");
  root.removeProperty("--accent-border-subtle");
  root.removeProperty("--accent-contrast");
}

const BRANDING_EVENT = "branding-actualizada";

/** AppLayout monta el sidebar una sola vez y no vuelve a pedir la
 * configuración de empresa al navegar; sin esto, guardar un logo/color
 * nuevo en Configuración no se reflejaba en el menú hasta recargar la
 * página. ConfiguracionPage llama a esto tras guardar; AppLayout escucha
 * y vuelve a consultar la configuración. */
export function notifyBrandingChanged() {
  window.dispatchEvent(new Event(BRANDING_EVENT));
}

export function onBrandingChanged(callback: () => void): () => void {
  window.addEventListener(BRANDING_EVENT, callback);
  return () => window.removeEventListener(BRANDING_EVENT, callback);
}
