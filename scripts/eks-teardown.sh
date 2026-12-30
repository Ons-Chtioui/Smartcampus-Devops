#!/usr/bin/env bash
# ------------------------------------------------------------------
# eks-teardown.sh — suppression COMPLÈTE de ce qui coûte, à lancer à la
# fin de CHAQUE séance Learner Lab.
#
# Ordre de suppression (le plus sûr d'abord) :
#   1. Applications ArgoCD (le finalizer supprime aussi les ressources
#      Kubernetes, donc le Service frontend et SON NLB) ;
#   2. Helm release du monitoring, puis namespaces smartcampus/monitoring/
#      argocd (supprime PVC EBS et tout reliquat, dont d'éventuels LB) ;
#   3. Cluster EKS par eksctl (nœuds, VPC/NAT, piles CloudFormation) ;
#   4. Vérification par scripts/verify-cleanup.sh (étape séparée).
#
# Sécurité : le script refuse de tourner si le contexte kubectl actif
# n'est pas celui du cluster "smartcampus" (protège docker-desktop).
# ------------------------------------------------------------------
set -euo pipefail

REGION="${AWS_REGION:-us-east-1}"
CLUSTER="smartcampus"
CTX_EXPECTED=":${CLUSTER}"

# 0) Contexte kubectl : on doit viser le cluster du projet
CURRENT_CTX=$(kubectl config current-context 2>/dev/null || echo "")
if [ "${CURRENT_CTX#arn:aws:eks:${REGION}:}" != "${CURRENT_CTX}" ]; then
    # Contexte ARN : accepter uniquement s'il finit par /cluster/smartcampus
    case "$CURRENT_CTX" in
        *"/cluster/${CLUSTER}") ;;
        *) echo "Contexte kubectl = ${CURRENT_CTX} : ce n'est pas le cluster ${CLUSTER}. Abandon."; exit 1 ;;
    esac
elif [[ "$CURRENT_CTX" != *"$CTX_EXPECTED"* ]]; then
    echo "Contexte kubectl = '${CURRENT_CTX}' : attendu cluster '${CLUSTER}'."
    echo " Lance : aws eks update-kubeconfig --name ${CLUSTER} --region ${REGION}"
    exit 1
fi

echo "Ce script SUPPRIME le cluster EKS '${CLUSTER}' et toutes ses ressources."
read -r -p "Taper exactement 'supprimer' pour continuer : " CONFIRM
[ "$CONFIRM" = "supprimer" ] || { echo "Abandon."; exit 1; }

# 1) ArgoCD : la racine d'abord (cascade sur les Applications enfants)
kubectl -n argocd delete application smartcampus-root --ignore-not-found=true

# 2) Monitoring (Helm) puis namespaces applicatifs
helm -n monitoring uninstall kube-prometheus-stack --ignore-not-found 2>/dev/null || true
kubectl delete namespace smartcampus  --ignore-not-found=true --timeout=180s || true
kubectl delete namespace monitoring   --ignore-not-found=true --timeout=180s || true
kubectl delete namespace argocd       --ignore-not-found=true --timeout=180s || true

# 3) Cluster EKS : préférer le fichier de config (mêmes rôles LabRole),
#    repli sur le nom du cluster si le fichier a été modifié.
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
if [ -f "$ROOT/eks/cluster.yaml" ]; then
    eksctl delete cluster -f "$ROOT/eks/cluster.yaml" --wait || \
    eksctl delete cluster --name "$CLUSTER" --region "$REGION" --wait
else
    eksctl delete cluster --name "$CLUSTER" --region "$REGION" --wait
fi

echo "Suppression demandée. Lancer ensuite : bash scripts/verify-cleanup.sh"
