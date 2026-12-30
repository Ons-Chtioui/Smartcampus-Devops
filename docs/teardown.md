# Suppression des ressources (fin de CHAQUE séance)

Le laboratoire expire en fin de session, mais le crédit se consomme tant
que les ressources existent. La suppression est donc une exigence, pas
une option.

## Procédure scriptée

```bash
# 1) Tout supprimer (confirmation demandée ; refuse si le contexte
#    kubectl n'est pas celui du cluster smartcampus)
bash scripts/eks-teardown.sh

# 2) Vérifier qu'il ne reste rien de facturable
bash scripts/verify-cleanup.sh
```

`eks-teardown.sh` enchaîne : suppression de la root Application ArgoCD
(cascade : Services, donc le NLB du frontend), désinstallation de la pile
monitoring, suppression des namespaces `smartcampus`, `monitoring`,
`argocd` (donc des PVC EBS), puis `eksctl delete cluster` (nœuds, VPC,
NAT, piles CloudFormation).

## Vérification manuelle en console (complément)

Parcourir ces écrans us-east-1 et vérifier l'absence de ressources
« smartcampus » :

1. EC2 → Instances (y compris arrêtées).
2. EC2 → Load Balancers (v2 et classiques).
3. EC2 → Volumes EBS et Snapshots.
4. VPC → NAT Gateways (supprimées avec le VPC eksctl).
5. CloudFormation → piles `eksctl-smartcampus*` (aucune en échec).
6. EKS → Clusters.
7. Budgets (si le budget a pu être créé) → supprimer
   `smartcampus-budget` pour laisser le compte propre.

Les dépôts ECR `smartcampus/*` peuvent être conservés entre séances
(coût marginal) ou vidés : `aws ecr batch-delete-image ...` par dépôt.

## Repli si un élément reste bloqué

- **Pile CloudFormation en DELETE_FAILED** : la sélectionner,
  « Delete → enter rollback » ; sinon noter la ressource bloquante
  (souvent un sous-réseau/NLB orphelin) et la supprimer directement.
- **Volume EBS restant** : console EC2 → Volumes → supprimer.
- **NLB restant** : console EC2 → Load Balancers → supprimer.
- Consigner toute ressource impossible à supprimer dans
  `docs/learner-lab.md` (limites du laboratoire).

## Après vérification

1. Relever le crédit restant du laboratoire (capture).
2. Comparer à la valeur du début de séance (voir `docs/costs.md`).
3. Seulement ensuite : **End Lab**.
