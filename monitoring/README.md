# Monitoring Prometheus + Grafana (EKS)

Chart utilisé : **kube-prometheus-stack 96.13.1** (appVersion v0.96.0,
compatible Kubernetes ≥ 1.25, donc EKS 1.37). Source de la version, vérifiée
le 2026-12-30 : [`prometheus-community/helm-charts`, fichier
`charts/kube-prometheus-stack/Chart.yaml`](https://github.com/prometheus-community/helm-charts/blob/main/charts/kube-prometheus-stack/Chart.yaml).

## Contenu

| Fichier | Rôle |
|---|---|
| `monitoring/values.yaml` | Surcharges du chart : rétention 2 j/2 Go, sans persistance disque, Alertmanager off, règles par défaut off, Grafana ClusterIP, ressources modestes |
| `monitoring/dashboards/jvm-dashboard.yaml` | Dashboard Grafana JVM (heap, GC, CPU, threads) |
| `monitoring/dashboards/http-dashboard.yaml` | Dashboard Grafana HTTP (requêtes/s, p95, erreurs 5xx) |
| `helm/spring-service/templates/servicemonitor.yaml` | ServiceMonitor généré par le chart applicatif quand `serviceMonitor.enabled: true` |
| `helm/spring-service/values/<service>.yaml` | `serviceMonitor.enabled: true` pour les 6 services Spring |

Le frontend (Nginx) n'expose pas de métriques Prometheus : aucun
ServiceMonitor pour lui ; ses pods restent supervisés par les sondes
liveness/readiness.

## Installation (à lancer soi-même)

```bash
# 1. Chart (version épinglée) — le mot de passe admin est passé à
#    l'installation, jamais commité
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo update
helm upgrade --install kube-prometheus-stack prometheus-community/kube-prometheus-stack \
  --version 96.13.1 \
  -n monitoring --create-namespace \
  -f monitoring/values.yaml \
  --set grafana.adminPassword=<MOT_DE_PASSE_CHOISI>

# 2. Dashboards applicatifs (ConfigMaps chargées par le sidecar Grafana)
kubectl apply -f monitoring/dashboards/ -n monitoring

# 3. Accès Grafana (ClusterIP => port-forward obligatoire)
kubectl port-forward -n monitoring svc/kube-prometheus-stack-grafana 3000:80
# puis http://localhost:3000 (admin / mot de passe choisi)

# 4. Accès Prometheus (vérification des cibles)
kubectl port-forward -n monitoring svc/kube-prometheus-stack-prometheus 9090:9090
```

## Vérifications attendues

1. `kubectl -n monitoring get pods` : prometheus, operator, grafana,
   kube-state-metrics et node-exporter en `Running`.
2. Dans Prometheus (http://localhost:9090 → Status → Targets) : les cibles
   des 6 services Spring apparaissent (ServiceMonitors du namespace
   `smartcampus`, chemin `/actuator/prometheus`, port `http`).
3. Dans Grafana : dashboards « Smart Campus - JVM des microservices » et
   « Smart Campus - Requêtes HTTP via la passerelle » présents et affichant
   des séries dès que le trafic passe (connexion, relevé, chat).
4. Générer du trafic HTTP pour peupler le dashboard HTTP (ex. page de
   login plusieurs fois).

## Repli sur le tag `application`

Les requêtes des dashboards regroupent les séries par le tag
`application` (configuré via `management.metrics.tags.application` dans
les `application.properties`). Si ce tag n'apparaît pas sur les séries
(comportement dépendant de la version Spring Boot), remplacer dans le
JSON des dashboards `by (application)` par `by (job)` : le label `job`
des ServiceMonitors identifie de la même façon chaque service.

## Coût et dimensionnement

Les surcharges ajoutent environ 0,5 vCPU et 1,2 Gio de requêtes au
cluster (déjà comptés dans le dimensionnement de eks/README.md : 2 nœuds
t3.large). Sans persistance disque ni règles par défaut, aucun volume
EBS supplémentaire n'est créé pour le monitoring.
