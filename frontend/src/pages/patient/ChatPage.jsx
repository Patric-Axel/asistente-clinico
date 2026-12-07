import { useState } from 'react';
import { api } from '../../api';

export default function ChatPage() {
  const [messages, setMessages] = useState([]);
  const [draft, setDraft] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');

  async function sendMessage(event) {
    event.preventDefault();
    const content = draft.trim();
    if (!content || sending) return;
    const updated = [...messages, { role: 'user', content }];
    setMessages(updated);
    setDraft('');
    setSending(true);
    setError('');
    try {
      const result = await api.assistant.sendMessages(updated);
      setMessages([...updated, { role: 'assistant', content: result.response }]);
    } catch {
      setMessages(updated);
      setError('No se pudo enviar el mensaje. Inténtalo de nuevo.');
    } finally {
      setSending(false);
    }
  }

  function restartConversation() {
    setMessages([]);
    setDraft('');
    setError('');
  }

  return (
    <section className="page-stack">
      <div className="page-heading">
        <div>
          <p className="eyebrow">TU ESPACIO DE SALUD</p>
          <h1>Asistente virtual</h1>
          <p className="page-description">Consulta información disponible para ti.</p>
        </div>
        <span className="heading-illustration" aria-hidden="true">✦</span>
      </div>

      <section className="welcome-panel" aria-labelledby="assistant-title">
        <div className="welcome-copy">
          <div className="assistant-avatar" aria-hidden="true">s</div>
          <p className="eyebrow">ASISTENTE SERENA</p>
          <h2 id="assistant-title">¿En qué puedo ayudarte?</h2>
          <p>Puedo responder consultas generales y buscar doctores disponibles. La gestión de citas aún no está habilitada.</p>
        </div>
        <div className="conversation-preview" aria-label="Conversación con el asistente">
          <div aria-live="polite" aria-label="Mensajes de la conversación">
            {messages.length === 0 && <div className="preview-message assistant-message">Hola, ¿en qué puedo ayudarte?</div>}
            {messages.map((message, index) => <div key={`${index}-${message.role}`} className={`preview-message ${message.role === 'user' ? 'patient-message' : 'assistant-message'}`}>{message.content}</div>)}
            {sending && <div className="preview-message assistant-message">Estoy preparando una respuesta…</div>}
          </div>
          {error && <p role="alert">{error}</p>}
          <form className="preview-input" onSubmit={sendMessage}>
            <input aria-label="Escribe tu mensaje" value={draft} onChange={(event) => setDraft(event.target.value)} maxLength={2000} placeholder="Escribe tu consulta" disabled={sending} />
            <button className="send-mark" type="submit" aria-label="Enviar mensaje" disabled={sending || !draft.trim()}>↑</button>
          </form>
          <button type="button" onClick={restartConversation} disabled={sending}>Reiniciar conversación</button>
        </div>
      </section>

      <div className="info-grid">
        <article className="info-card"><span className="info-icon coral" aria-hidden="true">✚</span><div><h3>Encuentra especialistas</h3><p>Conoce a los doctores disponibles para tu atención.</p></div></article>
        <article className="info-card"><span className="info-icon sage" aria-hidden="true">◷</span><div><h3>Organiza tus citas</h3><p>Revisa horarios y mantén tus citas en un solo lugar.</p></div></article>
      </div>
    </section>
  );
}
