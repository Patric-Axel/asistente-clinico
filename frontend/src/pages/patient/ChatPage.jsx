export default function ChatPage() {
  // Placeholder: la interfaz del chat se implementa en la semana 2 (tarea S2-10).
  return (
    <section>
      <h1>Asistente virtual</h1>
      <p className="muted">Aquí podrás pedir, confirmar y cancelar tus citas conversando con el asistente.</p>
      <div className="chat-placeholder">
        <p>El chat estará disponible próximamente.</p>
        <input type="text" placeholder="Escribe tu mensaje…" disabled aria-label="Mensaje" />
      </div>
    </section>
  );
}
