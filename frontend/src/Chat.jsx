import { useEffect, useRef, useState } from 'react';
import { api } from './api';

const SUGGESTIONS = [
  'Quelle est ma moyenne générale ?',
  'Dans quelle matière ai-je ma meilleure moyenne ?',
  'Combien ai-je d\'absences non justifiées ?',
];

export default function Chat() {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const bottom = useRef(null);

  useEffect(() => { bottom.current?.scrollIntoView({ behavior: 'smooth' }); }, [messages, loading]);

  async function send(text) {
    text = text.trim();
    if (!text || loading) return;
    setInput('');
    setMessages((m) => [...m, { role: 'user', text }]);
    setLoading(true);
    try {
      const res = await api('agent-service/agent/chat', { method: 'POST', body: { message: text } });
      setMessages((m) => [...m, { role: 'bot', text: res.reponse }]);
    } catch (err) {
      setMessages((m) => [...m, { role: 'error', text: err.message }]);
    } finally {
      setLoading(false);
    }
  }

  // Efface la mémoire côté serveur (utile pour montrer la mémoire pendant la démo)
  async function reset() {
    try { await api('agent-service/agent/memoire', { method: 'DELETE' }); } catch { /* ignoré */ }
    setMessages([]);
  }

  return (
    <div className="card chat-card">
      <div className="chat" aria-live="polite">
        {messages.length === 0 && (
          <div className="chat-empty">
            <p>Posez une question sur vos notes ou vos absences.</p>
            <div className="chips">
              {SUGGESTIONS.map((s) => <button key={s} className="chip" onClick={() => send(s)}>{s}</button>)}
            </div>
          </div>
        )}
        {messages.map((m, i) => <div key={i} className={`bubble ${m.role}`}>{m.text}</div>)}
        {loading && <div className="bubble bot typing">L'assistant consulte vos données...</div>}
        <div ref={bottom} />
      </div>
      <form className="chat-input" onSubmit={(e) => { e.preventDefault(); send(input); }}>
        <input aria-label="Votre message" placeholder="Écrivez votre question" value={input}
               onChange={(e) => setInput(e.target.value)} />
        <button type="submit" className="btn" disabled={loading}>Envoyer</button>
        <button type="button" className="btn ghost" onClick={reset}>Nouvelle conversation</button>
      </form>
    </div>
  );
}
