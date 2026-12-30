# Sécurité et IAM (Learner Lab)

## Périmètre IAM

- Aucune création d'utilisateur, de rôle ou de politique n'est possible :
  le rôle existant **LabRole** (`arn:aws:iam::<ACCOUNT_ID>:role/LabRole`)
  sert à la fois de rôle du cluster EKS et de rôle d'instance des nœuds
  (`eks/cluster.yaml`).
- **Sans OIDC ni IRSA** : les composants qui nécessitent des crédits AWS
  (addon `aws-ebs-csi-driver` ; en option l'AWS Load Balancer Controller)
  les obtiennent depuis le rôle du nœud, pas depuis un rôle dédié. C'est
  un compromis assumé de l'environnement ; le moindre privilège réel
  serait impossible à y mettre en œuvre.

## Cloisonnement réseau

| Composant | Exposition |
|---|---|
| frontend | seul public : Service LoadBalancer → NLB (HTTP) |
| gateway-service, services Spring | ClusterIP uniquement |
| postgresql | Service headless (`clusterIP: None`), jamais sorti du cluster |
| Grafana / Prometheus | ClusterIP, accès par port-forward uniquement |

Limitation documentée : **HTTP uniquement** — aucun domaine, donc aucun
TLS/HTTPS sur l'entrée publique ; les secrets applicatifs ne transitent
donc que dans un cadre de démonstration pédagogique. À écrire
explicitement dans le rapport.

## Conteneurs

- Pods Spring : `runAsNonRoot`, `runAsUser/Group 10001`,
  `allowPrivilegeEscalation: false`, `capabilities.drop: [ALL]` —
  identiques dans les charts Helm (bloc `podSecurityContext` /
  `containerSecurityContext`).
- Frontend : `runAsNonRoot` + durcissement du conteneur.
- Images finales basées JRE/alpine (pas de JDK ni d'outils de build).

## Secrets

- Le Secret Kubernetes `smartcampus-secrets` (DB_PASSWORD, JWT_SECRET,
  GEMINI_API_KEY) est créé **à la main** : jamais commité ; seul
  `k8s/examples/secret.example.yaml` figure dans Git.
- Le code ne contient aucun secret en dur : tout vient de variables
  d'environnement (`envFrom` ConfigMap + `secretKeyRef`).
- Jenkins : les identifiants AWS (avec session token) et le PAT GitHub
  sont des credentials Jenkins ; `withCredentials` masque les valeurs
  dans les journaux ; le PAT est limité au dépôt privé avec
  `contents:write`.

## Chaîne d'approvisionnement

- Dépôt Git privé ; Jenkins construit à partir de ce seul dépôt.
- **Trivy** en contrôle bloquant (`--exit-code 1`, sévérité paramétrable,
  rapport archivé) avant tout push ECR.
- Tags d'images immuables `<build>-<sha7>` : pas de tag mutable type
  `latest`, traçabilité commit ↔ image ↔ déploiement.

## Budget

- Tentative `scripts/aws-budget.sh` (budget mensuel + notification e-mail) ;
  si `AccessDenied` (fréquent avec LabRole) : repli sur le compteur de
  crédit du laboratoire, capture pour le rapport — voir `docs/costs.md`.
