const ITEMS = [
  ['Comment est calculée ma moyenne générale ?', "Chaque matière a une moyenne de ses notes. La moyenne générale est la moyenne de ces moyennes, pondérée par le coefficient de chaque matière."],
  ['Pourquoi vois-je un bandeau « Données partielles » ?', "Un service est momentanément indisponible. Vos notes et absences restent affichées, mais certaines informations (nom, coefficients, moyenne générale) peuvent manquer. Réessayez dans un instant."],
  ["Que peut me dire l'assistant IA ?", "Il répond sur vos notes, vos absences et votre moyenne en consultant vos données réelles. Il peut aussi simuler une moyenne. Il ne peut jamais consulter les données d'un autre étudiant."],
  ["Pourquoi mon compte n'est rattaché à aucun étudiant ?", "Un compte créé par inscription doit être relié à un étudiant par l'administration. Contactez-la pour activer l'accès à votre relevé."],
  ['Ma session a expiré, que faire ?', "Par sécurité, la connexion dure 24 heures. Reconnectez-vous pour obtenir un nouveau jeton."],
];

export default function Faq() {
  return (
    <div className="card faq">
      {ITEMS.map(([q, a]) => (
        <details key={q}>
          <summary>{q}</summary>
          <p>{a}</p>
        </details>
      ))}
    </div>
  );
}
