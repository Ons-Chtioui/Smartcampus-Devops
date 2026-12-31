# Cluster Amazon EKS « smartcampus » — procédure et dimensionnement

Région unique : **us-east-1**. Aucune commande de cette page n'est exécutée
par l'agent : tout est à lancer soi-même, avec les identifiants temporaires
du Learner Lab (clé + secret + **AWS_SESSION_TOKEN** exportés, sinon toutes
les commandes échouent).

## 1. Versions retenues (vérifiées le 2026-12-30, sources officielles)

| Composant | Version | Source |
|---|---|---|
| eksctl | dernière version stable | [github.com/eksctl-io/eksctl](https://github.com/eksctl-io/eksctl) — vérifier avec `eksctl version` qu'elle accepte Kubernetes 1.37 |
| Kubernetes (EKS) | 1.37 | [EKS Kubernetes versions](https://docs.aws.amazon.com/eks/latest/userguide/kubernetes-versions.html), [annonce 1.37](https://aws.amazon.com/about-aws/whats-new/2026/10/amazon-eks-distro-kubernetes-version-1-37/) |
| AWS Load Balancer Controller (option) | chart 3.8 / controller v3.8.0 | [releases kubernetes-sigs](https://github.com/kubernetes-sigs/aws-load-balancer-controller/releases), [doc EKS lbc-helm](https://docs.aws.amazon.com/eks/latest/userguide/lbc-helm.html) |
| EBS CSI (addon) | version par défaut de l'addon | [cluster.yaml](cluster.yaml) |

## 2. Création du cluster (séance dédiée, 15 à 25 minutes)

```bash
# a. Exporter les identifiants du laboratoire (session en cours)
export AWS_ACCESS_KEY_ID=... AWS_SECRET_ACCESS_KEY=... AWS_SESSION_TOKEN=...
export AWS_REGION=us-east-1
aws sts get-caller-identity     # doit répondre avant de continuer

# b. Remplacer l'identifiant de compte dans le fichier (phase 6 :
#    scripts/set-account-id.sh fait la même chose pour tout le dépôt)
sed -i "s/__ACCOUNT_ID__/<ACCOUNT_ID>/g" eks/cluster.yaml

# b-bis. Vérifier l'outil : dernière version stable d'eksctl, et capacité à
#        prendre en charge la version Kubernetes de cluster.yaml (dry-run)
eksctl version
eksctl create cluster -f eks/cluster.yaml --dry-run

# c. Créer le cluster (rôle cluster LabRole + nœuds LabRole, sans OIDC)
eksctl create cluster -f eks/cluster.yaml

# d. Kubeconfig local
aws eks update-kubeconfig --name smartcampus --region us-east-1
kubectl get nodes
```

## 3. Stockage gp3

```bash
kubectl apply -f eks/storageclass-gp3.yaml
kubectl get storageclass        # gp3 doit porter (default)
```

Le PVC de PostgreSQL (2 Gio) est créé par le chart `helm/postgres` avec
`persistence.storageClass: gp3` (surcharge posée dans
`argocd/apps/postgres.yaml`). Si l'addon `aws-ebs-csi-driver` échoue à
provisionner (PVC `Pending`), deux causes possibles :

1. **Le pod du driver n'obtient pas les droits** : sans IRSA il utilise le
   rôle du nœud (LabRole). Vérifier :
   `kubectl -n kube-system get pods | grep ebs-csi`.
   Plan B immédiat : basculer PostgreSQL en stockage éphémère —
   dans `argocd/apps/postgres.yaml`, remplacer le paramètre
   `persistence.storageClass` par `persistence.enabled=false`
   (les données sont alors perdues au redémarrage du pod : acceptable
   pour une démo, à écrire dans le rapport).
2. **Le driver est bien lancé mais le rôle LabRole manque d'autorisation
   EC2 (CreateVolume)** : même plan B, et consigner la limite.

## 4. Exposition publique du frontend

### Plan A (par défaut) : Service de type LoadBalancer

`helm/frontend/values.yaml` porte `exposure.mode: loadbalancer` : le
Service `frontend` est de type LoadBalancer, écoute sur le port public 80
et cible le port nommé `http` (8080 du conteneur Nginx). **Sans
annotation, EKS crée par défaut un Classic Load Balancer** (source :
documentation EKS, « Route TCP and UDP traffic with Network Load
Balancers ») ; le template du chart pose donc l'annotation
`service.beta.kubernetes.io/aws-load-balancer-type: "nlb"` — le cloud
provider intégré crée alors un Network Load Balancer avec cibles
instance, en s'appuyant sur le rôle des nœuds, **sans aucun contrôleur
à installer**. C'est la voie la plus sûre dans le laboratoire.

```bash
kubectl -n smartcampus get svc frontend \
  -o jsonpath='{.status.loadBalancer.ingress[0].hostname}'
# http://<dns-du-nlb>  (HTTP uniquement : aucun domaine, aucun HTTPS)
```

Sources : [EKS — Network Load Balancers](https://docs.aws.amazon.com/eks/latest/userguide/network-load-balancing.html)
(défaut Classic, NLB via annotations) et [annotations du cloud provider
AWS Kubernetes](https://cloud-provider-aws.sigs.k8s.io/service_controller/)
(valeur `nlb` de `aws-load-balancer-type`).

### Plan B (optionnel, après validation du plan A) : Ingress ALB

Exiger l'AWS Load Balancer Controller **sans IRSA** : le pod contrôleur
tourne avec le rôle du nœud (LabRole), qui doit disposer des droits
`elasticloadbalancing` et `ec2:Describe*`.

1. Installer le contrôleur version 3.8 : suivre la page officielle
   [Install the AWS Load Balancer Controller with Helm](https://docs.aws.amazon.com/eks/latest/userguide/lbc-helm.html)
   (la page donne le dépôt Helm et le numéro de chart exacts à utiliser ;
   vérifier aussi [les releases](https://github.com/kubernetes-sigs/aws-load-balancer-controller/releases)).
   Ne pas créer de service-account annoté, ne pas exécuter
   `eksctl create iamserviceaccount`.
2. Basculer l'exposition : dans `argocd/apps/frontend.yaml`, ajouter
   le paramètre Helm `exposure.mode=ingress` (commit + push ; ArgoCD
   applique : Service repasse en ClusterIP, l'Ingress classe `alb`
   apparaît).
3. `kubectl -n smartcampus get ingress frontend` pour récupérer le DNS ALB.

**Repli du plan B** : si le contrôleur ne parvient pas à créer l'ALB
(CREDENTIALS/Forbidden), rester sur le plan A (Service LoadBalancer),
qui satisfait déjà l'exigence « exposition par Load Balancer AWS » ;
noter la limite dans le rapport.

## 5. Après le cluster : déploiement applicatif

Reprendre `docs/ETAPES-MANUELLES-LEARNER-LAB.md` § E : création du Secret
`smartcampus-secrets`, installation d'ArgoCD, `kubectl apply -f
argocd/root-app.yaml`. Les étapes GitOps du Jenkinsfile mettent les tags
ECR dans Git ; ArgoCD déploie.

## 6. Dimensionnement et coût horaire

### Justification du nombre de nœuds

Requêtes posées par les manifests (identiques dans les charts Helm) :

| Composant | CPU (req) | Mémoire (req) | Mémoire (limite) |
|---|---|---|---|
| postgres | 100 m | 256 Mi | 512 Mi |
| discovery-service | 100 m | 384 Mi | 768 Mi |
| auth-service | 100 m | 384 Mi | 768 Mi |
| scolarite-service | 100 m | 384 Mi | 768 Mi |
| notes-service | 100 m | 384 Mi | 768 Mi |
| agent-service | 100 m | 512 Mi | 1 Gi |
| gateway-service | 100 m | 384 Mi | 768 Mi |
| frontend | 50 m | 64 Mi | 128 Mi |
| **Total applicatif** | **≈ 0,95 vCPU** | **≈ 2,4 Gio** | **≈ 5,5 Gio** |

Les limites mémoire cumulées (≈ 5,5 Gio) dépassent une instance
`t3.medium` (4 Gio) : un seul nœud de cette taille risque l'OOM. La
pile de monitoring (phase 5 : Prometheus + Grafana ≈ 0,5 vCPU /
1,2 Gio de requêtes) s'ajoute ensuite. Deux nœuds **t3.large**
(2 vCPU / 8 Gio chacun, taille maximale autorisée par le laboratoire)
fournissent 4 vCPU / 16 Gio : marge suffisante pour les requêtes, les
limites, les DaemonSets et le monitoring, avec un nœud suffisant
(minSize 1) pour une démo à coût réduit.

### Estimation horaire (us-east-1, prix on-demand publics)

| Poste | Prix unitaire | Coût pour le projet | Source |
|---|---|---|---|
| EC2 t3.large × 2 | 0,0832 $/h | **0,1664 $/h** | [EC2 On-Demand](https://aws.amazon.com/ec2/pricing/on-demand/) |
| Control plane EKS (support standard) | 0,10 $/cluster-h | **0,10 $/h** | [EKS pricing](https://aws.amazon.com/eks/pricing/) |
| NLB du frontend | 0,0225 $/h (+ 0,006 $/NLCU-h) | **≈ 0,03 $/h** | [ELB pricing](https://aws-us-east-1.amazon.com/elasticloadbalancing/pricing/) |
| EBS gp3 (2 Gio, PVC postgres) + disques nœuds (2×20 Gio) | 0,08 $/Go-mois | **≈ 0,005 $/h** | [Comparatif gp2/gp3](https://docs.aws.amazon.com/emr/latest/ManagementGuide/emr-plan-storage-compare-volume-types.html) |
| NAT Gateway (VPC créé par eksctl) | ≈ 0,045 $/h + données | **≈ 0,05 $/h** | à vérifier sur la facture du laboratoire |
| **Total indicatif** | | **≈ 0,35 $/h** | |

Soit ≈ **2,8 $ pour une séance de 8 heures**. La destruction complète en
fin de séance est donc l'exigence principale de maîtrise des coûts :
voir `scripts/eks-teardown.sh` et `docs/teardown.md`.

## 7. Plan B si la création du cluster est refusée

1. **Refus CloudFormation/VPC par eksctl** : créer le cluster par la
   console EKS — nom `smartcampus`, version 1.37, rôle de service
   **LabRole**, networking par défaut ; puis un groupe de nœuds géré
   `smartcampus-workers` : type `t3.large`, 2 nœuds, rôle d'instance
   **LabRole**, addons `vpc-cni`, `coredns`, `kube-proxy`,
   `aws-ebs-csi-driver` ajoutés dans la console.
   Poursuivre à l'étape `aws eks update-kubeconfig` ci-dessus.
2. **Refus de création EKS au sens large (quota/permission)** : documenter
   l'erreur (capture), démontrer le déploiement complet sur Kubernetes
   (Docker Desktop) avec les mêmes charts et ArgoCD, et consigner la
   limite dans `docs/learner-lab.md`.
3. **Nœuds bloqués en capacité insuffisante** : essayer `t3.medium`
   (2 vCPU / 4 Gio) ×2 avec le plan B PostgreSQL emptyDir, ou une autre
   taille ≤ large disponible dans le laboratoire.
