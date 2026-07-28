export function fechaMinimaEnvio(): string {
  const d = new Date();
  d.setDate(d.getDate() + 13);
  return d.toISOString().slice(0, 10);
}
