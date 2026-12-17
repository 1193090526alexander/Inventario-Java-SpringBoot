/** Formatea un número como notación científica "mantisa×10^exponente"
 * (ej: 200 -> "2×10^2"), para que Esporas/ml y UFC/ml se muestren igual
 * a como se registraron. */
export function formatearCientifica(valor: number): string {
  if (valor === 0) return "0";
  const [mantisaStr, expStr] = valor.toExponential().split("e");
  return `${mantisaStr}×10^${Number(expStr)}`;
}
