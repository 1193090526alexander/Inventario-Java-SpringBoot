import { useState, type FormEvent } from "react";
import { useAuth } from "../../../core/auth/AuthContext";
import { CultureField } from "../components/CultureField";
import styles from "./LoginPage.module.css";

export function LoginPage() {
  const { loginConCredenciales } = useAuth();
  const [usuario, setUsuario] = useState("");
  const [contrasena, setContrasena] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setEnviando(true);
    try {
      await loginConCredenciales(usuario.trim(), contrasena);
    } catch {
      setError("Usuario o contraseña incorrectos");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className={styles.stage}>
      <CultureField />
      <div className={styles.veil} aria-hidden="true" />

      <div className={styles.center}>
        <div className={styles.mark} aria-hidden="true">
          <svg viewBox="0 0 32 32">
            <circle cx="16" cy="16" r="15" fill="#ffffff" fillOpacity="0.12" />
            <circle cx="16" cy="16" r="15" fill="none" stroke="#ffffff" strokeOpacity="0.55" strokeWidth="1" />
            <circle cx="12" cy="12" r="2.4" fill="#ffffff" />
            <circle cx="20" cy="10" r="1.6" fill="#ffffff" opacity="0.85" />
            <circle cx="21" cy="19" r="2.1" fill="#ffffff" opacity="0.7" />
            <circle cx="11" cy="21" r="1.4" fill="#ffffff" opacity="0.6" />
          </svg>
        </div>

        <h1 className={styles.wordmark}>Inbacter</h1>

        <form className={styles.form} onSubmit={handleSubmit}>
          <label className={styles.field}>
            <span className={styles.fieldLabel}>Usuario</span>
            <input
              className={styles.input}
              type="text"
              autoComplete="username"
              required
              value={usuario}
              onChange={(e) => setUsuario(e.target.value)}
            />
          </label>
          <label className={styles.field}>
            <span className={styles.fieldLabel}>Contraseña</span>
            <input
              className={styles.input}
              type="password"
              autoComplete="current-password"
              required
              value={contrasena}
              onChange={(e) => setContrasena(e.target.value)}
            />
          </label>

          {error ? <p className={styles.error}>{error}</p> : null}

          <div className={styles.actions}>
            <button className={styles.primaryAction} type="submit" disabled={enviando}>
              {enviando ? "Ingresando…" : "Iniciar sesión"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
