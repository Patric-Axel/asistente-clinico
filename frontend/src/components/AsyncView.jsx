/** Muestra carga, error o el contenido según el estado devuelto por useAsync. */
export default function AsyncView({ state, children }) {
  if (state.loading) return <p className="muted" role="status">Cargando…</p>;
  if (state.error) return <p className="error" role="alert">{state.error.message}</p>;
  return children(state.data);
}
