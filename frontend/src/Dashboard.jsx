import { useEffect, useState } from 'react';
import { api } from './api';
import Icon from './icons';

export default function Dashboard({ session, isAdmin, go }) {
  const [d, setD] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    (async () => {
      try {
        if (isAdmin) {
          const [e, c, m, n] = await Promise.all([
            api('scolarite-service/etudiants'), api('scolarite-service/classes'),
            api('scolarite-service/matieres'), api('notes-service/notes'),
          ]);
          setD({
            kpis: [
              { label: 'Étudiants', value: e.length, icon: 'users', tab: 'etudiants' },
              { label: 'Classes', value: c.length, icon: 'grid', tab: 'classes' },
              { label: 'Matières', value: m.length, icon: 'book', tab: 'matieres' },
              { label: 'Notes saisies', value: n.length, icon: 'edit', tab: 'notes' },
            ],
            recent: n.slice(-5).reverse(),
          });
        } else if (session.etudiantId) {
          setD({ releve: await api(`notes-service/releves/${session.etudiantId}`) });
        } else {
          setD({});
        }
      } catch (err) { setError(err.message); }
    })();
  }, []);

  const r = d?.releve;

  return (
    <>
      <section className="hello">
        <div>
          <h2>Bonjour, {session.username}</h2>
          <p>{isAdmin ? "Voici l'état de la scolarité aujourd'hui." : 'Voici un aperçu de votre parcours.'}</p>
        </div>
        <button className="btn light" onClick={() => go('chat')}>Poser une question à l'assistant</button>
      </section>

      {error && <p className="error banner-error" role="alert">{error}</p>}
      {d && !isAdmin && !r && <div className="card pad"><p className="error">Ce compte n'est rattaché à aucun étudiant.</p></div>}

      {d?.kpis && (
        <>
          <div className="kpis">
            {d.kpis.map((k) => (
              <button key={k.label} className="card kpi" onClick={() => go(k.tab)}>
                <span className="kpi-icon"><Icon name={k.icon} /></span>
                <span className="kpi-value">{k.value}</span>
                <span className="kpi-label">{k.label}</span>
              </button>
            ))}
          </div>
          <div className="card pad">
            <h3>Dernières notes saisies</h3>
            {d.recent.length === 0 && <p className="muted">Aucune note pour le moment.</p>}
            <ul className="list">
              {d.recent.map((n) => (
                <li key={n.id}>
                  <span><strong>{n.etudiantNom}</strong> <span className="muted">{n.matiereNom} ({n.type})</span></span>
                  <strong>{n.valeur} / 20</strong>
                </li>
              ))}
            </ul>
          </div>
        </>
      )}

      {r && (
        <>
          {r.modeDegrade && <div className="banner-warn" role="status"><strong>Données partielles.</strong> {r.avertissements.join(' | ')}</div>}
          <div className="kpis">
            <div className="card kpi static"><span className="kpi-icon"><Icon name="file" /></span>
              <span className="kpi-value">{r.moyenneGenerale ?? '...'}</span><span className="kpi-label">Moyenne générale</span></div>
            <div className="card kpi static"><span className="kpi-icon"><Icon name="clock" /></span>
              <span className="kpi-value">{r.nombreAbsences}</span><span className="kpi-label">Absences ({r.absencesNonJustifiees} non justifiées)</span></div>
            <div className="card kpi static"><span className="kpi-icon"><Icon name="book" /></span>
              <span className="kpi-value">{r.lignes.length}</span><span className="kpi-label">Matières évaluées</span></div>
            <div className="card kpi static"><span className="kpi-icon"><Icon name="users" /></span>
              <span className="kpi-value small">{r.etudiant?.classeNom || '-'}</span><span className="kpi-label">Classe</span></div>
          </div>
          <div className="card pad">
            <h3>Mes moyennes par matière</h3>
            {r.lignes.length === 0 && <p className="muted">Aucune note enregistrée.</p>}
            {r.lignes.map((l) => (
              <div key={l.matiereId} className="matiere-row">
                <div className="matiere-head"><span>{l.matiereNom}</span><strong>{l.moyenne} / 20</strong></div>
                <div className="bar"><i style={{ width: `${Math.min(100, l.moyenne * 5)}%` }} /></div>
              </div>
            ))}
          </div>
        </>
      )}
    </>
  );
}
