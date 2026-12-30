import { useEffect, useState } from 'react';
import { api } from './api';
import Icon from './icons';

const emptyForm = (fields) =>
  Object.fromEntries(fields.map((f) => [f.name, f.type === 'checkbox' ? false : '']));

export default function CrudPage({ path, base = path, columns, fields = [], readOnly = false }) {
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState(emptyForm(fields));
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [q, setQ] = useState('');

  async function load() {
    setLoading(true);
    setError('');
    try { setRows(await api(path)); }
    catch (e) { setError(e.message); }
    finally { setLoading(false); }
  }
  useEffect(() => { load(); }, [path]);

  const change = (f, e) =>
    setForm({ ...form, [f.name]: f.type === 'checkbox' ? e.target.checked : e.target.value });

  function toPayload() {
    const body = {};
    fields.forEach((f) => {
      const v = form[f.name];
      if (f.type === 'number') body[f.name] = v === '' ? null : Number(v);
      else if (f.type === 'ids') body[f.name] = String(v).split(',').map((s) => s.trim()).filter(Boolean).map(Number);
      else if (f.type === 'date') body[f.name] = v || null;
      else body[f.name] = v;
    });
    return body;
  }

  async function submit(e) {
    e.preventDefault();
    setError('');
    try {
      await api(editingId ? `${base}/${editingId}` : base, {
        method: editingId ? 'PUT' : 'POST',
        body: toPayload(),
      });
      cancel();
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  function edit(row) {
    setEditingId(row.id);
    setForm(Object.fromEntries(fields.map((f) => [
      f.name,
      f.type === 'ids' ? (row[f.name] || []).join(', ')
        : f.type === 'checkbox' ? !!row[f.name]
        : row[f.name] ?? '',
    ])));
  }

  function cancel() { setEditingId(null); setForm(emptyForm(fields)); }

  async function remove(id) {
    if (!window.confirm('Supprimer cet élément ?')) return;
    setError('');
    try { await api(`${base}/${id}`, { method: 'DELETE' }); load(); }
    catch (err) { setError(err.message); }
  }

  const show = (v) => (typeof v === 'boolean' ? (v ? 'oui' : 'non') : v ?? '');
  const visible = q.trim()
    ? rows.filter((r) => columns.some((c) => String(show(r[c.key])).toLowerCase().includes(q.trim().toLowerCase())))
    : rows;

  return (
    <>
      {!readOnly && (
        <form onSubmit={submit} className="card form-panel">
          <h3>{editingId ? `Modifier l'élément ${editingId}` : 'Ajouter un élément'}</h3>
          <div className="fields">
            {fields.map((f) => (
              f.type === 'select' ? (
                <select key={f.name} aria-label={f.label} value={form[f.name]} onChange={(e) => change(f, e)}>
                  <option value="">{f.label}</option>
                  {f.options.map((o) => <option key={o}>{o}</option>)}
                </select>
              ) : f.type === 'checkbox' ? (
                <label key={f.name} className="check">
                  <input type="checkbox" checked={form[f.name]} onChange={(e) => change(f, e)} /> {f.label}
                </label>
              ) : (
                <input key={f.name} aria-label={f.label} placeholder={f.label}
                       type={f.type === 'number' ? 'number' : f.type === 'date' ? 'date' : 'text'} step="any"
                       value={form[f.name]} onChange={(e) => change(f, e)} />
              )
            ))}
            <button type="submit" className="btn">{editingId ? 'Enregistrer' : 'Ajouter'}</button>
            {editingId && <button type="button" className="btn ghost" onClick={cancel}>Annuler</button>}
          </div>
        </form>
      )}

      {error && <p className="error banner-error" role="alert">{error}</p>}

      <div className="card table-card">
        <div className="table-toolbar">
          <label className="search"><Icon name="search" size={16} />
            <input placeholder="Rechercher dans le tableau" aria-label="Rechercher" value={q} onChange={(e) => setQ(e.target.value)} />
          </label>
          <span className="muted">{visible.length} élément(s)</span>
        </div>
        {loading ? <p className="muted pad">Chargement...</p> : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  {columns.map((c) => <th key={c.key}>{c.label}</th>)}
                  {!readOnly && <th />}
                </tr>
              </thead>
              <tbody>
                {visible.map((r, i) => (
                  <tr key={r.id ?? i}>
                    {columns.map((c) => <td key={c.key}>{show(r[c.key])}</td>)}
                    {!readOnly && (
                      <td className="actions">
                        <button className="btn sm ghost" onClick={() => edit(r)}>Modifier</button>
                        <button className="btn sm danger" onClick={() => remove(r.id)}>Supprimer</button>
                      </td>
                    )}
                  </tr>
                ))}
                {rows.length === 0 && (
                  <tr><td colSpan={columns.length + 1} className="muted empty">
                    {readOnly ? 'Rien à afficher pour le moment.' : 'Aucun élément. Utilisez le formulaire ci-dessus pour en ajouter un.'}
                  </td></tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  );
}
