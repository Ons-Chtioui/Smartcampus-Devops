# Ce que je fais moi-même (Learner Lab)

## A. Avant de commencer
1. Vérifier que le code source poussé est complet : Actuator et Prometheus dans les 6 pom.xml, ligne `/actuator/health/**` dans les 4 SecurityConfig, et le CorsConfig de la Gateway (désormais intégré dans gateway-service/src/main/java/com/poly/gatewayservice/).
2. Déplacer mon vrai `.env` hors du dossier (ex. C:\Users\moi\secrets\smartcampus.env). Lancer Docker avec `docker compose --env-file C:\Users\moi\secrets\smartcampus.env up -d`.
3. Tester : 8 conteneurs `healthy`, connexion, relevé, chat.
4. `git init -b main`, vérifier qu'aucun .env n'est suivi, commit, push sur GitHub (privé).

## B. À chaque séance Learner Lab
1. Start Lab, attendre le voyant vert, puis AWS Details > Show.
2. Copier les 3 valeurs (access key, secret, session token) dans `~/.aws/credentials` (section [default]) et `region = us-east-1` dans `~/.aws/config`.
3. `aws sts get-caller-identity` doit répondre.
4. Mettre à jour dans Jenkins les credentials `aws-ecr` (clé et secret) et `aws-session-token`.
5. Créer une seule fois le credential Jenkins `github-token` (username/password) : username = compte GitHub, password = personal access token avec droit `contents:write` sur le dépôt privé. L'étape GitOps du pipeline en a besoin pour pousser les tags d'images dans Git.

## C. Une seule fois
1. `bash scripts/aws-setup-ecr.sh` (7 dépôts ECR).
2. Jenkins : job `smartcampus-ci`, build avec FORCE_ALL, USE_SESSION_TOKEN coché. Captures : pipeline, Trivy, ECR.
3. Budget : essayer `bash scripts/aws-budget.sh mon@email` (phase 6). Si AccessDenied : capture de l'erreur et du compteur de crédit du laboratoire.

## D. Avancement par phases
Après chaque phase : relire les modifications, lancer les tests locaux, commit et push.

## E. Création du cluster (séance dédiée, 3 heures devant moi)
1. `bash scripts/set-account-id.sh`, commit, push.
2. Relire eks/cluster.yaml et le coût horaire estimé.
3. `eksctl create cluster -f eks/cluster.yaml` (15 à 25 minutes). Si le laboratoire refuse : plan B de eks/README.md (création par la console avec LabRole).
4. `aws eks update-kubeconfig --name smartcampus --region us-east-1`, puis `kubectl get nodes`.
5. Suivre eks/README.md : classe de stockage, Load Balancer Controller (si utilisé), ArgoCD.
6. Créer le Secret à la main (jamais dans Git) :
   kubectl create namespace smartcampus
   kubectl create secret generic smartcampus-secrets -n smartcampus --from-env-file=C:\Users\moi\secrets\smartcampus.env
7. `kubectl apply -f argocd/root-app.yaml`, puis `kubectl get pods -n smartcampus`.
8. Récupérer l'adresse publique : `kubectl get svc frontend -n smartcampus` (ou `get ingress`). Tester connexion, relevé, chat, panne de scolarite-service.
9. Monitoring : installation selon monitoring/README.md, port-forward de Grafana, captures.

## F. Fin de CHAQUE séance (obligatoire)
1. `bash scripts/eks-teardown.sh`, puis `bash scripts/verify-cleanup.sh`.
2. Vérifier à la main dans la console : EC2, Load Balancers, Volumes EBS, NAT Gateways, CloudFormation.
3. Noter le crédit restant du laboratoire.
4. Seulement ensuite : End Lab.

## G. Captures à prendre
Voir docs/captures.md (créé en phase 6).
