import { useState } from 'react';
import { api } from './api';

export default function Login({ onLogin }) {
  const [mode, setMode] = useState('login'); // 'login' ou 'register'
  const [form, setForm] = useState({ username: '', password: '', email: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const body = mode === 'login' ? { username: form.username, password: form.password } : form;
      onLogin(await api(`auth-service/auth/${mode}`, { method: 'POST', body }));
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="login-page">
      <aside className="hero" aria-hidden="true">
        <i /><i /><i /><i />
        <div className="hero-text">
          <h1>Smart Campus</h1>
          <p>Vos notes, vos absences et un assistant qui répond à vos questions, au même endroit.</p>
        </div>
      </aside>

      <main className="login-form">
        <h2>{mode === 'login' ? 'Connexion' : 'Créer un compte'}</h2>
        <p className="muted">
          {mode === 'login' ? 'Entrez vos identifiants pour accéder à votre espace.' : 'Un compte étudiant doit ensuite être rattaché par l\'administration.'}
        </p>
        <form onSubmit={submit}>
          <label>Nom d'utilisateur
            <input name="username" autoComplete="username" value={form.username} onChange={change} required />
          </label>
          <label>Mot de passe
            <input name="password" type="password" autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
                   value={form.password} onChange={change} required />
          </label>
          {mode === 'register' && (
            <label>Email
              <input name="email" type="email" value={form.email} onChange={change} />
            </label>
          )}
          {error && <p className="error" role="alert">{error}</p>}
          <button type="submit" className="btn" disabled={busy}>
            {busy ? 'Un instant...' : mode === 'login' ? 'Se connecter' : 'Créer le compte'}
          </button>
        </form>
        <button className="linkbtn" onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(''); }}>
          {mode === 'login' ? 'Pas encore de compte ? Inscrivez-vous' : 'Déjà inscrit ? Connectez-vous'}
        </button>
      </main>
    </div>
  );
}
