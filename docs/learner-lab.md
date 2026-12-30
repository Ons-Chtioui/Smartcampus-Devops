# Limites de l'environnement Learner Lab et contournements

Ce document récapitule chaque contrainte rencontrée et la réponse
apportée dans le projet, pour le rapport final.

## 1. Identifiants temporaires

- **Limite** : clé/secret/jeton de session expirant en fin de séance ;
  l'absence de `AWS_SESSION_TOKEN` casse toute commande AWS.
- **Contournement** : scripts lisant tous l'environnement (aucun secret
  écrit) ; Jenkinsfile avec credential `aws-session-token` et paramètre
  `USE_SESSION_TOKEN` ; procédure de rafraîchissement à chaque séance
  (`docs/ETAPES-MANUELLES-LEARNER-LAB.md` § B).

## 2. Aucune création IAM

- **Limite** : impossible de créer rôles/politiques ; seul `LabRole`
  existe.
- **Contournement** : LabRole comme rôle du cluster **et** des nœuds ;
  ni OIDC ni IRSA ; l'addon EBS CSI (et en option le contrôleur ALB)
  s'appuient sur le rôle du nœud. Plans B écrits (`eks/README.md`
  § 3 et § 4) si les permissions réelles de LabRole sont insuffisantes :
  PostgreSQL en emptyDir (données perdues au redémarrage du pod, à
  signaler dans le rapport), exposition maintenue par Service
  LoadBalancer sans contrôleur.

## 3. AWS Budgets probablement refusé

- **Limite** : `budgets:*` absent de LabRole.
- **Contournement** : `scripts/aws-budget.sh` gère l'`AccessDenied`
  proprement ; alternative retenue : compteur de crédit du laboratoire
  avec captures (`docs/costs.md`).

## 4. Taille d'instances plafonnée (« large »)

- **Limite** : pas d'instance au-delà de large.
- **Contournement** : 2 × t3.large ; dimensionnement justifié par les
  requêtes/limites des manifests (`eks/README.md` § 6). Repli
  t3.medium ×2 + emptyDir documenté en cas de pénurie de capacité.

## 5. Région unique

- **Limite** : us-east-1 imposé.
- **Contournement** : région codée en dur dans `eks/cluster.yaml`,
  le Jenkinsfile, tous les scripts et docs.

## 6. Crédit limité

- **Limite** : budget du labo restreint ; le cluster coûte ≈ 0,35 $/h.
- **Contournement** : dimensionnement au plus juste, économies listées
  dans `docs/costs.md`, et **suppression complète obligatoire** à chaque
  fin de séance (`scripts/eks-teardown.sh`,
  `scripts/verify-cleanup.sh`, `docs/teardown.md`).

## 7. Dépôt GitHub privé + ArgoCD

- **Limite** : ArgoCD ne peut pas cloner un dépôt privé de façon
  anonyme.
- **Contournement** : déclarer le dépôt dans ArgoCD avec un PAT de
  lecture. Point à vérifier au premier sync réel (voir Risques, phase 2).

## 8. Exposition HTTP uniquement

- **Limite** : aucun domaine DNS ; entrée publique en HTTP seul.
- **Contournement** : aucune prétention de production ; limitation écrite
  dans `docs/security-iam.md` et à rappeler dans le rapport.

## 9. Incertitudes restantes à trancher en séance

- Chemins des `valueFiles` Helm hors du répertoire du chart :
  comportement de la version d'ArgoCD installée (repli documenté :
  valeurs inline).
- Noms exacts des métriques Micrometer pour les dashboards
  (repli `by (job)` documenté dans `monitoring/README.md`).
- Prix du NAT et des NLCU : à confronter au compteur de crédit réel.
