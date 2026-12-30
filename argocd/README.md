# ArgoCD — GitOps Smart Campus

Le dépôt GitHub `Ons-Chtioui/Smartcampus-Devops` (branche `main`) est la
source de vérité unique. ArgoCD converge le cluster vers son état.

## Contenu

| Fichier | Rôle |
|---|---|
| `root-app.yaml` | Application racine (app-of-apps) : lit `argocd/apps/` et crée une Application par fichier |
| `apps/smartcampus-config.yaml` | wave 0 — namespace `smartcampus` + ConfigMap `smartcampus-config` (depuis `k8s/`, filtré) |
| `apps/postgres.yaml` | wave 1 — chart `helm/postgres`, storageClass gp3 |
| `apps/discovery-service.yaml` | wave 2 — chart `helm/spring-service` + values discovery |
| `apps/auth-service.yaml` | wave 3 — idem auth |
| `apps/scolarite-service.yaml` | wave 3 — idem scolarite |
| `apps/notes-service.yaml` | wave 3 — idem notes |
| `apps/agent-service.yaml` | wave 3 — idem agent |
| `apps/gateway-service.yaml` | wave 4 — idem gateway |
| `apps/frontend.yaml` | wave 5 — chart `helm/frontend` |

Ordre de synchronisation (sync-waves) : config → postgres → discovery →
services métier → gateway → frontend.

## Déploiement (à exécuter soi-même, jamais par l'agent)

```bash
# 1. Installer ArgoCD dans son namespace
kubectl create namespace argocd
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# 2. Mot de passe initial admin
kubectl -n argocd get secret argocd-initial-admin-secret \
  -o jsonpath='{.data.password}' | base64 -d ; echo

# 3. Accès à l'interface (port-forward)
kubectl port-forward svc/argocd-server -n argocd 8080:443

# 4. Déclarer le projet (seule commande manuelle nécessaire)
kubectl apply -n argocd -f argocd/root-app.yaml
```

## Après le premier sync

- Le Secret `smartcampus-secrets` (DB_PASSWORD, JWT_SECRET, GEMINI_API_KEY)
  reste à créer à la main dans le namespace `smartcampus` — jamais dans Git.
- Tags d'images : l'étape GitOps du Jenkinsfile met à jour
  `image.repository` / `image.tag` dans `helm/spring-service/values/<service>.yaml`
  et `helm/frontend/values.yaml`, puis pousse le commit ; ArgoCD déploie
  automatiquement la nouvelle version. Les blocs `parameters` commentés dans
  les Applications restent un repli manuel en cas de besoin.
- Les référentiels `imagePullPolicy: IfNotPresent` des charts conviennent aux
  tags immuables `<build>-<sha7>` produits par la CI.

## Changer les réplicas par commit Git (TP5)

Modifier `replicaCount` dans `helm/spring-service/values/<service>.yaml`,
committer, pousser : ArgoCD applique automatiquement (auto-sync + selfHeal).
Toute modification manuelle par `kubectl scale` est annulée par selfHeal.
