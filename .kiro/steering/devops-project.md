# Contexte permanent : mini-projet DevOps Smart Campus (AWS Academy Learner Lab)

## Règles absolues
- Ne jamais lire, ouvrir, afficher ni modifier un fichier `.env` ou contenant des secrets (clés AWS, jeton de session, JWT_SECRET, GEMINI_API_KEY, mots de passe). Utiliser uniquement `.env.example` et des variables.
- Ne jamais exécuter une commande qui crée, modifie ou supprime des ressources AWS (`aws ...`, `eksctl create/delete`, `terraform apply/destroy`), ni `kubectl`/`helm` contre un cluster autre que `docker-desktop`. Écrire ces commandes dans les scripts et la documentation : l'utilisateur les exécute.
- Ne jamais committer de secret en clair. Les Secrets Kubernetes sont créés à la main par l'utilisateur ; ne fournir que des modèles `*.example`.
- Ne jamais renommer ni changer les services, ports, noms de bases, noms de variables ou clés de Secret existants.
- Ne pas modifier le code Java ni le code React, sauf demande explicite.
- Ne pas inventer de version : vérifier la version stable actuelle dans la documentation officielle et la fixer (charts Helm, Kubernetes, addons EKS). Citer la source.

## Contraintes AWS Academy Learner Lab (à respecter dans TOUS les fichiers produits)
- Région : us-east-1 (le laboratoire n'autorise en général que us-east-1 et us-west-2). Ne jamais mettre une autre région sans me demander.
- Identifiants TEMPORAIRES (clé, secret et jeton de session) qui expirent à la fin de chaque session. Tout script doit lire les identifiants de l'environnement, y compris AWS_SESSION_TOKEN.
- Impossible de créer des utilisateurs, rôles ou politiques IAM. Le rôle existant est `LabRole` (ARN : arn:aws:iam::<ACCOUNT_ID>:role/LabRole). L'utiliser comme rôle du cluster EKS ET des nœuds. Donc : pas d'IRSA, pas d'OIDC, pas de `eksctl create iamserviceaccount`, pas de Terraform qui crée des rôles.
- Crédit limité : tout est dimensionné au plus juste. Les instances EC2 sont limitées en taille (au plus "large" en général). Prévoir la suppression complète de ce qui coûte (cluster, nœuds, load balancers, volumes) avant la fin de CHAQUE session.
- AWS Budgets est probablement refusé : le script de budget doit gérer l'erreur `AccessDenied` proprement et la documentation doit expliquer l'alternative (compteur de crédit du laboratoire, capture d'écran).
- Exposition publique : par défaut Service de type LoadBalancer sur le frontend (valeur `exposure.mode: loadbalancer`). Fournir aussi l'option `exposure.mode: ingress` (Ingress classe alb, AWS Load Balancer Controller utilisant le rôle des nœuds, sans IRSA) à essayer ensuite, avec plan B documenté.
- Stockage PostgreSQL : essayer le volume EBS (addon aws-ebs-csi-driver utilisant le rôle des nœuds). Plan B documenté : `persistence.enabled: false` (emptyDir), en précisant que les données sont perdues au redémarrage du pod.

## Architecture existante (à conserver telle quelle)
| Module | Port | Base PostgreSQL | Particularité |
|---|---|---|---|
| discovery-service | 8761 | aucune | Eureka (conservé) |
| gateway-service | 8887 | aucune | Spring Cloud Gateway WebFlux, routage dynamique via Eureka |
| auth-service | 8085 | db_auth | émet le JWT |
| scolarite-service | 8081 | db_scolarite | |
| notes-service | 8083 | db_notes | Feign + Resilience4j vers scolarite-service |
| agent-service | 8084 | aucune | Spring AI + Google Gemini |
| frontend | 8080 (Nginx) | aucune | proxifie /<nom>-service/ vers gateway-service:8887 |

- Spring Boot 4.2.1, Java 17. Un seul PostgreSQL (StatefulSet) avec 3 bases créées par init.sql.
- Images : `<ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/smartcampus/<service>:<tag>`, tags immuables `<n° de build>-<7 caractères du commit>`.
- ConfigMap `smartcampus-config` : DB_HOST, DB_PORT, DB_USER, EUREKA_URL, EUREKA_PREFER_IP, CORS_ALLOWED_ORIGINS, GATEWAY_URL.
- Secret `smartcampus-secrets` (créé à la main) : DB_PASSWORD, JWT_SECRET, GEMINI_API_KEY.
- Sondes : /actuator/health/liveness et /actuator/health/readiness ; métriques : /actuator/prometheus. Utilisateur non-root 10001. Namespace : `smartcampus`.
- Les manifestes de référence sont dans `k8s/` (validés sur Docker Desktop). Le Jenkinsfile (build sélectif, Trivy, push ECR) est la référence pour la CI.

## Exigences du cahier des charges
Déploiement obligatoire sur Amazon EKS ; Deployments, Services, ConfigMaps, Secrets, Ingress ; exposition par Load Balancer AWS ; Helm Charts ; ArgoCD (GitOps) ; Prometheus + Grafana sur EKS ; moindre privilège ; alerte de budget (ou justification) ; procédure de suppression documentée ; documentation avec schéma d'architecture et liste de captures. Bonus seulement après validation du reste.

## Exigences des TP
TP4 : ConfigMap + envFrom, scaling, mise à jour continue. TP5 : charts validés (`helm lint`, `helm template`), dépôt Git source de vérité, ArgoCD à synchronisation automatique, changement de réplicas par commit Git. Documentation et commentaires en français.

## Façon de travailler
Par phases. À la fin de chaque phase : fichiers créés ou modifiés, un choix de conception par ligne, commandes de test locales, points à faire manuellement, risques. Puis s'arrêter et attendre ma validation.
