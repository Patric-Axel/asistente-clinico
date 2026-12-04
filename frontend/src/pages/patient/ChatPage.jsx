export default function ChatPage() {
  return (
    <section className="page-stack">
      <div className="page-heading">
        <div>
          <p className="eyebrow">TU ESPACIO DE SALUD</p>
          <h1>Asistente virtual</h1>
          <p className="page-description">Hola, qué bueno tenerte aquí. Pronto podrás organizar tus citas con ayuda de nuestro asistente.</p>
        </div>
        <span className="heading-illustration" aria-hidden="true">✦</span>
      </div>

      <section className="welcome-panel" aria-labelledby="assistant-title">
        <div className="welcome-copy">
          <div className="assistant-avatar" aria-hidden="true">s</div>
          <p className="eyebrow">ASISTENTE SERENA</p>
          <h2 id="assistant-title">Estamos preparando este espacio</h2>
          <p>Muy pronto podrás consultar doctores, encontrar horarios y gestionar tus citas en una conversación sencilla.</p>
        </div>
        <div className="conversation-preview" aria-label="Vista previa del asistente">
          <div className="preview-message assistant-message">Hola, ¿en qué puedo ayudarte con tus citas?</div>
          <div className="preview-message patient-message">Quiero encontrar un horario disponible</div>
          <div className="preview-input"><span>Tu conversación estará disponible próximamente</span><span className="send-mark" aria-hidden="true">↑</span></div>
        </div>
      </section>

      <div className="info-grid">
        <article className="info-card"><span className="info-icon coral" aria-hidden="true">✚</span><div><h3>Encuentra especialistas</h3><p>Conoce a los doctores disponibles para tu atención.</p></div></article>
        <article className="info-card"><span className="info-icon sage" aria-hidden="true">◷</span><div><h3>Organiza tus citas</h3><p>Revisa horarios y mantén tus citas en un solo lugar.</p></div></article>
      </div>
    </section>
  );
}
