import { useEffect, useState } from 'react';
import { api } from './api';

export default function Releve({ session, isAdmin }) {
  const [id, setId] = useState(session.etudiantId ?? '');
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  async function load(targetId = id) {
    setError('');
    setData(null);
    try { setData(await api(`notes-service/releves/${targetId}`)); }
    catch (e) { setError(e.message); }
  }

  // Un étudiant voit directement son relevé
  useEffect(() => { if (!isAdmin && session.etudiantId) load(session.etudiantId); }, []);

  if (!isAdmin && !session.etudiantId) {
    return <div className="card pad"><p className="error">
      Ce compte n'est rattaché à aucun étudiant : l'administration doit le lier à un étudiant.
    </p></div>;
  }

  return (
    <>
      {isAdmin && (
        <div className="card form-panel">
          <div className="fields">
            <input type="number" aria-label="Identifiant de l'étudiant" placeholder="Identifiant de l'étudiant"
                   value={id} onChange={(e) => setId(e.target.value)} />
            <button className="btn" onClick={() => load()}>Afficher le relevé</button>
          </div>
        </div>
      )}
      {error && <p className="error banner-error" role="alert">{error}</p>}

      {data && (
        <>
          {data.modeDegrade && (
            <div className="banner-warn" role="status">
              <strong>Données partielles.</strong> {data.avertissements.join(' | ')}
            </div>
          )}
          <div className="stats">
            <div className="card stat main">
              <span className="stat-label">Moyenne générale</span>
              <span className="stat-value">{data.moyenneGenerale ?? '...'}<small>{data.moyenneGenerale != null && ' / 20'}</small></span>
              {data.moyenneGenerale == null && <span className="stat-note">Non calculable pour le moment</span>}
            </div>
            <div className="card stat">
              <span className="stat-label">Absences</span>
              <span className="stat-value">{data.nombreAbsences}</span>
              <span className="stat-note">dont {data.absencesNonJustifiees} non justifiée(s)</span>
            </div>
            <div className="card stat">
              <span className="stat-label">Étudiant</span>
              <span className="stat-name">{data.etudiant?.prenom} {data.etudiant?.nom}</span>
              <span className="stat-note">{data.etudiant?.classeNom || 'Classe non renseignée'}</span>
            </div>
          </div>

          <div className="card table-card">
            <div className="table-wrap">
              <table>
                <thead><tr><th>Matière</th><th>Coefficient</th><th>Notes saisies</th><th>Moyenne</th></tr></thead>
                <tbody>
                  {data.lignes.map((l) => (
                    <tr key={l.matiereId}>
                      <td>{l.matiereNom}</td>
                      <td>{l.matiereIndisponible ? '?' : l.coefficient}</td>
                      <td>{l.nombreNotes}</td>
                      <td><strong>{l.moyenne}</strong></td>
                    </tr>
                  ))}
                  {data.lignes.length === 0 && <tr><td colSpan="4" className="muted empty">Aucune note enregistrée.</td></tr>}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </>
  );
}
