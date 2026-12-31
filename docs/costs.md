# Coûts et maîtrise du budget (us-east-1)

## Estimation horaire du projet

Dimensionnement : 2 nœuds `t3.large` (justification détaillée dans
`eks/README.md` § 6 : requêtes applicatives ≈ 0,95 vCPU / 2,4 Gio,
limites mémoire cumulées ≈ 5,5 Gio, plus la pile monitoring).

| Poste | Prix unitaire (us-east-1, on-demand) | Coût projet |
|---|---|---|
| EC2 t3.large × 2 | 0,0832 $/h | 0,1664 $/h |
| Control plane EKS (support standard) | 0,10 $/cluster-h | 0,10 $/h |
| NLB du frontend (annotation `aws-load-balancer-type: nlb` — sinon Classic LB par défaut) | 0,0225 $/h (+ 0,006 $/NLCU-h) | ≈ 0,03 $/h |
| EBS gp3 : PVC postgres 2 Gio + disques nœuds 2×20 Gio | 0,08 $/Go-mois | ≈ 0,005 $/h |
| NAT Gateway (VPC eksctl) | ≈ 0,045 $/h + données | ≈ 0,05 $/h |
| **Total indicatif** | | **≈ 0,35 $/h** |

Sources officielles (consultées le 2026-12-30) : [EC2 On-Demand](https://aws.amazon.com/ec2/pricing/on-demand/),
[EKS pricing](https://aws.amazon.com/eks/pricing/),
[ELB pricing](https://aws-us-east-1.amazon.com/elasticloadbalancing/pricing/),
[gp2 vs gp3](https://docs.aws.amazon.com/emr/latest/ManagementGuide/emr-plan-storage-compare-volume-types.html).

## Coût par séance

Une séance de démonstration de **8 heures** coûte donc ≈ **2,8 $** de
ressources facturables. Le contrôle effectif reste la **suppression
systématique en fin de séance** (`docs/teardown.md`) : un cluster oublié
plusieurs jours épuiserait seul le crédit du laboratoire.

## Choix d'économie appliqués

1. Rétention Prometheus de 2 jours, aucune persistance disque pour
   Prometheus/Grafana (aucun PVC EBS de monitoring).
2. Alertmanager et règles par défaut du chart monitoring désactivés.
3. Stockage PostgreSQL borné à 2 Gio en gp3 (moins cher que gp2 à
   capacité égale).
4. Un seul NLB : le front ; tout le reste en ClusterIP.
5. `minSize: 1` sur le groupe de nœuds : une démo à coût réduit reste
   possible avec un seul nœud + plan B PostgreSQL emptyDir.
6. Disques racine des nœuds réduits à 20 Gio.
7. Images scannées avant push : éviter les reconstructions inutiles
   (build sélectif du Jenkinsfile).

## Alerte de budget

- Tentative automatisée : `bash scripts/aws-budget.sh mon@email 10`
  (budget mensuel 10 $ + notification e-mail à 80 %).
- **Comportement attendu dans le laboratoire** : `AccessDenied`, car
  LabRole ne détient en général pas `budgets:*`. Le script le gère
  proprement (message de repli, sortie 0) afin de documenter la tentative.
- **Alternative officielle (retenue)** : relever le **compteur de
  crédit du laboratoire** au début et à la fin de chaque séance et en
  conserver deux captures (voir `docs/captures.md`).
