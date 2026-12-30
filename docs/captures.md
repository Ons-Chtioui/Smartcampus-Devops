# Liste ordonnée des captures d'écran du rapport

Chaque capture mentionne l'écran/source et la commande associée quand
elle existe. Nommer les fichiers `captures/NN-<libellé>.png` et les
ranger dans un dossier `captures/` hors Git si elles contiennent des
identifiants visibles (jamais le contenu des secrets eux-mêmes).

## A. Local / CI

1. **01-docker-compose-healthy.png** — `docker compose ps` : les 8
   conteneurs `healthy`.
2. **02-jenkins-pipeline.png** — job `smartcampus-ci` vert, étapes
   visibles (Build → Trivy → Push ECR → GitOps).
3. **03-trivy-rapport.png** — rapport `trivy-<service>.txt` archivé
   (résumé des vulnérabilités, aucune CRITICAL bloquante).
4. **04-ecr-repositories.png** — console ECR : dépôts
   `smartcampus/<service>` avec tags immuables `<build>-<sha7>`.
5. **05-gitops-commit.png** — historique Git de `main` montrant le
   commit `ci(gitops): deploiement des images ...` produit par la CI.

## B. Infrastructure AWS

6. **06-budget-erreur.png** — sortie de `scripts/aws-budget.sh` avec
   l'erreur `AccessDenied` (preuve de la tentative) — ou budget créé
   si accepté.
7. **07-credit-debut.png** — compteur de crédit du laboratoire en début
   de séance (alternative à l'alerte de budget).
8. **08-eks-cluster-console.png** — console EKS : cluster `smartcampus`
   actif, version 1.37.
9. **09-kubectl-nodes.png** — `kubectl get nodes` : 2 nœuds t3.large
   `Ready`.
10. **10-ec2-instances.png** — console EC2 : les 2 instances du groupe
    `smartcampus-workers` taguées `project=smartcampus`.
11. **11-storageclass-gp3.png** — `kubectl get storageclass` : `gp3
    (default)`.

## C. GitOps

12. **12-argocd-applications.png** — UI ArgoCD : les 9 Applications
    `Synced/Healthy`, sync-waves visibles.
13. **13-argocd-root-tree.png** — vue arbre de la root Application
    (app-of-apps).
14. **14-selfheal-scale.png** — avant/après du `kubectl scale` sur le
    frontend : ArgoCD rétablit la valeur de Git (démonstration selfHeal).
15. **15-replicas-par-commit.png** — diff Git de
    `helm/spring-service/values/auth-service.yaml` (`replicaCount`) et
    pods correspondants à jour (démonstration TP5).

## D. Exploitation

16. **16-pods-smartcampus.png** — `kubectl -n smartcampus get pods` :
    tous `Running/Ready`.
17. **17-svc-frontend-nlb.png** — `kubectl -n smartcampus get svc
    frontend` : type LoadBalancer avec DNS externe.
18. **18-app-login.png** — page de connexion accessible via le DNS NLB
    (recette HTTP).
19. **19-app-releve-chat.png** — relevé de notes et conversation avec
    l'agent (parcours complet via la passerelle).
20. **20-panne-scolarite.png** — `kubectl -n smartcampus scale deploy
    scolarite-service --replicas=0` puis comportement résilient de
    notes-service (Feign + Resilience4j).

## E. Monitoring

21. **21-monitoring-pods.png** — `kubectl -n monitoring get pods`.
22. **22-prometheus-targets.png** — Prometheus UI → Status → Targets :
    les 6 cibles Spring (`/actuator/prometheus`).
23. **23-grafana-jvm.png** — dashboard « Smart Campus - JVM des
    microservices » peuplé (heap, GC, CPU).
24. **24-grafana-http.png** — dashboard « Smart Campus - Requêtes HTTP
    via la passerelle » peuplé (requêtes/s, p95).

## F. Suppression et coût

25. **25-teardown-sortie.png** — sortie de `scripts/eks-teardown.sh`
    (confirmation et suppression).
26. **26-verify-cleanup.png** — sortie de `scripts/verify-cleanup.sh`
    : uniquement des lignes `[OK]`.
27. **27-credit-fin.png** — compteur de crédit du laboratoire en fin de
    séance, à comparer avec la capture 07.
