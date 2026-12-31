# Architecture — Smart Campus sur AWS (Learner Lab)

## Vue d'ensemble

```mermaid
flowchart LR
    subgraph DEV["Poste développeur"]
        U["Utilisateur (navigateur, HTTP)"]
        OP["Ingénieur : kubectl / helm / eksctl / aws CLI"]
    end

    subgraph GH["GitHub (privé, source de vérité)"]
        REPO["Ons-Chtioui/Smartcampus-Devops\n(branche main)"]
    end

    subgraph CI["Jenkins (conteneur local)"]
        J["Pipeline smartcampus-ci\nbuild sélectif"]
        T["Scan Trivy"]
    end

    subgraph AWS["AWS us-east-1"]
        ECR["ECR : smartcampus/<service>:<tag>"]

        subgraph EKS["Cluster EKS 'smartcampus' (LabRole, sans OIDC)"]
            subgraph ARG["namespace argocd"]
                ARGO["ArgoCD\nauto-sync prune + selfHeal"]
            end
            subgraph MON["namespace monitoring"]
                PROM["Prometheus"]
                GRAF["Grafana (ClusterIP)"]
            end
            subgraph SC["namespace smartcampus"]
                PG[("PostgreSQL StatefulSet\n3 bases, EBS gp3, headless")]
                DISC["discovery-service\nEureka"]
                GW["gateway-service\n8887"]
                AUTH["auth-service"]
                SCO["scolarite-service"]
                NOT["notes-service"]
                AGENT["agent-service\nGemini"]
                FE["frontend (Nginx)\nService LoadBalancer"]
            end
            NLB["Network Load Balancer\nDNS public HTTP"]
        end
    end

    U -->|HTTP :80| NLB --> FE
    FE -->|/<service>/ via Nginx| GW
    GW <-->|routage via Eureka| DISC
    GW --> AUTH & SCO & NOT & AGENT
    AUTH & SCO & NOT --> PG
    AGENT -.->|API externe| GEMINI["Google Gemini"]

    OP -->|"push code"| REPO
    REPO -->|"pollSCM"| J --> T -->|"push images"| ECR
    ECR -->|"pull"| FE & GW & AUTH & SCO & NOT & AGENT & DISC
    J -->|"étape GitOps : commit des tags"| REPO
    REPO -->|"app-of-apps + sync-waves"| ARGO -->|apply| SC & MON
    PROM -->|scrape /actuator/prometheus| GW & AUTH & SCO & NOT & AGENT & DISC
    GRAF --> PROM
    OP -->|"port-forward"| GRAF
```

## Lecture du schéma

- **CI** : Jenkins construit uniquement les services modifiés, scanne avec
  Trivy, pousse des images à tag immuable sur ECR, puis (étape GitOps)
  commite les nouveaux tags dans `helm/*/values*.yaml` : Git reste la seule
  source de vérité, aucun `kubectl` dans la CI.
- **GitOps** : ArgoCD (installé dans `argocd`) lit `argocd/apps/` via la
  root Application et synchronise par vagues : config → postgres →
  discovery → services métier → gateway → frontend.
- **Runtime** : seul le frontend est public ; son Service de type LoadBalancer porte l'annotation `service.beta.kubernetes.io/aws-load-balancer-type: "nlb"` — sans elle, EKS crée par défaut un Classic Load Balancer (source : documentation EKS, « Route TCP and UDP traffic with Network Load Balancers »). Gateway et services Spring sont en ClusterIP ; PostgreSQL est un StatefulSet derrière un Service headless, jamais exposé.
- **Stockage** : PVC EBS gp3 (2 Gio) pour PostgreSQL, créé par le chart
  `helm/postgres` ; plan B emptyDir documenté.
- **Monitoring** : Prometheus scrape `/actuator/prometheus` des six
  services via ServiceMonitors ; Grafana en ClusterIP, accessible par
  port-forward.
- **IAM** : rôle existant `LabRole` pour le cluster et les nœuds ;
  ni OIDC, ni IRSA, ni création de rôle (limite du laboratoire) ;
  détails dans `docs/security-iam.md`.

## Composants et ports

| Composant | Port | Base PostgreSQL | Exposition |
|---|---|---|---|
| frontend (Nginx) | 80 (Service) → 8080 (pod) | — | LoadBalancer NLB (annotation `aws-load-balancer-type: nlb`) |
| gateway-service | 8887 | — | ClusterIP |
| auth-service | 8085 | db_auth | ClusterIP |
| scolarite-service | 8081 | db_scolarite | ClusterIP |
| notes-service | 8083 | db_notes | ClusterIP |
| agent-service | 8084 | — (Gemini) | ClusterIP |
| discovery-service | 8761 | — | ClusterIP |
| postgres | 5432 | db_* | headless, interne |

## Références des versions

- eksctl : dernière version stable (à vérifier avec `eksctl version`, en s'assurant qu'elle accepte la version Kubernetes de `eks/cluster.yaml`) ; Kubernetes 1.37 : `eks/README.md` (source officielle citée).
- kube-prometheus-stack 96.13.1 : `monitoring/README.md`.
