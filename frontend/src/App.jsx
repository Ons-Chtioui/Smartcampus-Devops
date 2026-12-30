import { useEffect, useState } from 'react';
import { getSession, saveSession, clearSession } from './api';
import Login from './Login';
import CrudPage from './CrudPage';
import Releve from './Releve';
import Chat from './Chat';
import Dashboard from './Dashboard';
import Faq from './Faq';
import Icon from './icons';

const TYPES = ['DS', 'TP', 'EXAMEN'];

// Pages ADMIN : CRUD complet via la Gateway
const ADMIN_PAGES = {
  etudiants: {
    path: 'scolarite-service/etudiants',
    columns: [{ key: 'id', label: 'Id' }, { key: 'cin', label: 'CIN' }, { key: 'nom', label: 'Nom' },
              { key: 'prenom', label: 'Prénom' }, { key: 'email', label: 'Email' }, { key: 'classeNom', label: 'Classe' }],
    fields: [{ name: 'cin', label: 'CIN' }, { name: 'nom', label: 'Nom' }, { name: 'prenom', label: 'Prénom' },
             { name: 'email', label: 'Email' }, { name: 'classeId', label: 'Id de la classe', type: 'number' }],
  },
  classes: {
    path: 'scolarite-service/classes',
    columns: [{ key: 'id', label: 'Id' }, { key: 'nom', label: 'Nom' }, { key: 'niveau', label: 'Niveau' },
              { key: 'matiereIds', label: 'Matières (ids)' }],
    fields: [{ name: 'nom', label: 'Nom' }, { name: 'niveau', label: 'Niveau' },
             { name: 'matiereIds', label: 'Ids des matières (ex : 1, 2, 3)', type: 'ids' }],
  },
  matieres: {
    path: 'scolarite-service/matieres',
    columns: [{ key: 'id', label: 'Id' }, { key: 'nom', label: 'Nom' }, { key: 'coefficient', label: 'Coefficient' },
              { key: 'credits', label: 'Crédits' }, { key: 'enseignant', label: 'Enseignant' }],
    fields: [{ name: 'nom', label: 'Nom' }, { name: 'coefficient', label: 'Coefficient', type: 'number' },
             { name: 'credits', label: 'Crédits', type: 'number' }, { name: 'enseignant', label: 'Enseignant' }],
  },
  notes: {
    path: 'notes-service/notes',
    columns: [{ key: 'id', label: 'Id' }, { key: 'etudiantNom', label: 'Étudiant' }, { key: 'matiereNom', label: 'Matière' },
              { key: 'type', label: 'Type' }, { key: 'valeur', label: 'Note /20' }],
    fields: [{ name: 'idEtudiant', label: 'Id de l\'étudiant', type: 'number' },
             { name: 'idMatiere', label: 'Id de la matière', type: 'number' },
             { name: 'type', label: 'Type de note', type: 'select', options: TYPES },
             { name: 'valeur', label: 'Note (0 à 20)', type: 'number' }],
  },
  absences: {
    path: 'notes-service/absences',
    columns: [{ key: 'id', label: 'Id' }, { key: 'idEtudiant', label: 'Étudiant' }, { key: 'idMatiere', label: 'Matière' },
              { key: 'dateAbsence', label: 'Date' }, { key: 'justifiee', label: 'Justifiée' }, { key: 'motif', label: 'Motif' }],
    fields: [{ name: 'idEtudiant', label: 'Id de l\'étudiant', type: 'number' },
             { name: 'idMatiere', label: 'Id de la matière', type: 'number' },
             { name: 'dateAbsence', label: 'Date', type: 'date' },
             { name: 'justifiee', label: 'Justifiée', type: 'checkbox' }, { name: 'motif', label: 'Motif' }],
  },
};

const NAV_ADMIN = [
  ['Principal', [['accueil', 'Accueil', 'home'], ['releve', 'Relevés', 'file']]],
  ['Gestion', [['etudiants', 'Étudiants', 'users'], ['classes', 'Classes', 'grid'], ['matieres', 'Matières', 'book'],
               ['notes', 'Notes', 'edit'], ['absences', 'Absences', 'clock']]],
  ['Assistance', [['chat', 'Assistant IA', 'chat'], ['aide', 'Aide', 'help']]],
];
const NAV_USER = [
  ['Principal', [['accueil', 'Accueil', 'home'], ['releve', 'Mon relevé', 'file']]],
  ['Mon suivi', [['notes', 'Mes notes', 'edit'], ['absences', 'Mes absences', 'clock']]],
  ['Assistance', [['chat', 'Assistant IA', 'chat'], ['aide', 'Aide', 'help']]],
];

export default function App() {
  const [session, setSession] = useState(getSession());
  const [tab, setTab] = useState('accueil');

  const logout = () => { clearSession(); setSession(null); setTab('accueil'); };

  // Le JWT a expiré ou a été rejeté par un service
  useEffect(() => {
    window.addEventListener('session-expired', logout);
    return () => window.removeEventListener('session-expired', logout);
  }, []);

  if (!session) {
    return <Login onLogin={(s) => { saveSession(s); setSession(s); setTab('accueil'); }} />;
  }

  const isAdmin = session.roles.includes('ADMIN');
  const id = session.etudiantId;
  const nav = isAdmin ? NAV_ADMIN : NAV_USER;
  const current = nav.flatMap(([, items]) => items).find(([k]) => k === tab);
  const title = current?.[1];

  // Pages USER : lecture seule, uniquement les données de l'étudiant connecté
  const userPages = id ? {
    notes: { readOnly: true, path: `notes-service/notes/etudiant/${id}`,
             columns: [{ key: 'matiereNom', label: 'Matière' }, { key: 'type', label: 'Type' },
                       { key: 'valeur', label: 'Note /20' }, { key: 'dateNote', label: 'Date' }] },
    absences: { readOnly: true, path: `notes-service/absences/etudiant/${id}`,
                columns: [{ key: 'dateAbsence', label: 'Date' }, { key: 'idMatiere', label: 'Matière (id)' },
                          { key: 'justifiee', label: 'Justifiée' }, { key: 'motif', label: 'Motif' }] },
  } : {};
  const page = isAdmin ? ADMIN_PAGES[tab] : userPages[tab];

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand"><span className="mark" aria-hidden="true" />Smart Campus</div>
        <nav aria-label="Navigation principale">
          {nav.map(([group, items]) => (
            <div key={group} className="nav-group">
              <span className="nav-title">{group}</span>
              {items.map(([key, label, icon]) => (
                <button key={key} className={tab === key ? 'active' : ''} onClick={() => setTab(key)}>
                  <Icon name={icon} /> {label}
                </button>
              ))}
            </div>
          ))}
        </nav>
        <button className="logout" onClick={logout}><Icon name="logout" /> Déconnexion</button>
      </aside>

      <div className="main">
        <header className="topbar">
          <div>
            <h1>{title}</h1>
            <span className="crumb">Smart Campus / {title}</span>
          </div>
          <div className="user-chip">
            <span className="avatar">{session.username.slice(0, 2).toUpperCase()}</span>
            <div>
              <strong>{session.username}</strong>
              <span className={`badge ${isAdmin ? 'admin' : 'user'}`}>{isAdmin ? 'Administration' : 'Étudiant'}</span>
            </div>
          </div>
        </header>

        <main className="content">
          {tab === 'accueil' && <Dashboard session={session} isAdmin={isAdmin} go={setTab} />}
          {tab === 'releve' && <Releve key={session.username} session={session} isAdmin={isAdmin} />}
          {tab === 'chat' && <Chat />}
          {tab === 'aide' && <Faq />}
          {page && <CrudPage key={tab} {...page} />}
          {!page && !isAdmin && ['notes', 'absences'].includes(tab) && (
            <div className="card pad"><p className="error">Ce compte n'est rattaché à aucun étudiant.</p></div>
          )}
        </main>
      </div>
    </div>
  );
}
