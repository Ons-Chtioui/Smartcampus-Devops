// Adresse de l'API : vide en production (même origine, Nginx ou Ingress redirige vers la Gateway)
const BASE = import.meta.env.VITE_API_URL ?? '';

export const getSession = () => {
  try { return JSON.parse(localStorage.getItem('session')); } catch { return null; }
};
export const saveSession = (s) => localStorage.setItem('session', JSON.stringify(s));
export const clearSession = () => localStorage.removeItem('session');

function formatError(data, status) {
  if (data?.error) return data.error;
  // Erreurs de validation : { champ: message }
  if (data && typeof data === 'object' && !data.status) {
    return Object.entries(data).map(([k, v]) => `${k} : ${v}`).join(' | ');
  }
  if (status === 401) return 'Non authentifié';
  if (status === 403) return 'Accès refusé : droits insuffisants';
  return `Erreur ${status}`;
}

// Toutes les requêtes passent ici : le JWT est ajouté dans Authorization: Bearer
export async function api(path, { method = 'GET', body } = {}) {
  const session = getSession();
  const headers = { 'Content-Type': 'application/json' };
  if (session?.token) headers.Authorization = `Bearer ${session.token}`;

  const res = await fetch(`${BASE}/${path}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  if (res.status === 401 && session) window.dispatchEvent(new Event('session-expired'));
  if (res.status === 204) return null;

  let data = null;
  try { data = await res.json(); } catch { /* corps vide */ }

  if (!res.ok) {
    const err = new Error(formatError(data, res.status));
    err.status = res.status;
    throw err;
  }
  return data;
}
