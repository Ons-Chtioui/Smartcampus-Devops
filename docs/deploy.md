# Procédure de déploiement complet (EKS)

Ordre impératif ; chaque étape renvoie au document détaillé correspondant.
Toutes les commandes sont à lancer soi-même avec les identifiants
temporaires du laboratoire (y compris `AWS_SESSION_TOKEN`).

## 0. Local (préparation, une fois)

1. Code complet du dépôt cloné ; images locales vérifiées :
   `docker compose --env-file <chemin .env hors Git> up -d`.
   Référence : `docs/docker.md`.
2. Jenkins opérationnel avec les credentials `aws-ecr`,
   `aws-session-token`, `github-token` :
   `docs/ETAPES-MANUELLES-LEARNER-LAB.md` § B.

## 1. AWS — une seule fois

1. Dépôts ECR : `bash scripts/aws-setup-ecr.sh`.
2. Budget (tentative, repli compteur de crédit) :
   `bash scripts/aws-budget.sh mon@email.example`.

## 2. Images CI

1. Lancer le job `smartcampus-ci` (FORCE_ALL au premier build,
   USE_SESSION_TOKEN coché).
2. Vérifier : images sur ECR à tag `<build>-<sha7>`, et commit
   `ci(gitops)` poussé sur `main` (étape GitOps).

## 3. Cluster EKS (séance dédiée)

Suivre `eks/README.md` § 2 à § 4 : `set-account-id` (`bash
scripts/set-account-id.sh`), `eksctl create cluster -f eks/cluster.yaml`,
`update-kubeconfig`, StorageClass gp3. Plan B console documenté.

## 4. GitOps (ArgoCD)

1. Installer ArgoCD (`argocd/README.md`) et déclarer le dépôt privé avec
   un personal access token (lecture).
2. `kubectl apply -n argocd -f argocd/root-app.yaml`.
3. Créer le Secret applicatif (jamais dans Git) :
   `kubectl create secret generic smartcampus-secrets -n smartcampus \
    --from-literal=DB_PASSWORD=... --from-literal=JWT_SECRET=... \
    --from-literal=GEMINI_API_KEY=...`
4. Vérifier la convergence par vagues : `kubectl -n argocd get applications`,
   puis `kubectl -n smartcampus get pods`.

## 5. Monitoring

Suivre `monitoring/README.md` : chart épinglé, dashboards appliqués,
targets Prometheus vérifiées.

## 6. Exposition et recette

1. Récupérer le DNS du NLB : `kubectl -n smartcampus get svc frontend` (le Service du chart porte l'annotation `aws-load-balancer-type: nlb`, port public 80).
2. Recette HTTP : connexion (JWT), relevé de notes, chat (agent/Gemini),
   panne volontaire de scolarite-service (résilience notes-service).
3. En local (Docker Desktop), l'équivalent de l'entrée publique est le
   port-forward : `kubectl port-forward -n smartcampus svc/frontend 8080:80`.

## 7. Démonstrations TP (scaling / GitOps)

- **SelfHeal** : `kubectl -n smartcampus scale deploy frontend --replicas=3`
  puis observer le retour automatique à la valeur de Git par ArgoCD.
- **Changement de réplicas par commit Git (TP5)** : éditer
  `replicaCount` dans `helm/spring-service/values/auth-service.yaml`,
  committer, pousser ; ArgoCD applique sans commande kubectl.
- **Mise à jour continue** : un commit applicatif déclenche la CI
  (image neuve) puis l'étape GitOps (tag dans Git) puis le rolling
  update par ArgoCD.

## 8. Fin de séance

`bash scripts/eks-teardown.sh` puis `bash scripts/verify-cleanup.sh`
(voir `docs/teardown.md`), capture du crédit restant, End Lab.
