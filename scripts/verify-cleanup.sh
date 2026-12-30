#!/usr/bin/env bash
# ------------------------------------------------------------------
# verify-cleanup.sh — vérifier APRÈS eks-teardown.sh qu'il ne reste
# aucune ressource facturable du projet.
#
# Contrôle : EC2 (instances, y compris arrêtées), Load Balancers (v2 et
# classiques), volumes EBS, piles CloudFormation eksctl, cluster EKS.
# Les dépôts ECR (stockage d'images, coût faible) sont listés à titre
# d'information : à vider/réutiliser librement.
#
# Code retour : 0 si rien ne reste, 1 sinon (à corriger avant End Lab).
# ------------------------------------------------------------------
set -uo pipefail

REGION="${AWS_REGION:-us-east-1}"
FAIL=0

check() { # check <libellé> <0 si OK>
    if [ "$2" -eq 0 ]; then
        echo "[OK]    $1"
    else
        echo "[RESTE] $1"
        FAIL=1
    fi
}

# Cluster EKS
if aws eks describe-cluster --name smartcampus --region "$REGION" >/dev/null 2>&1; then
    check "cluster EKS smartcampus supprimé" 1
else
    check "cluster EKS smartcampus supprimé" 0
fi

# Instances EC2 (tous états) taguées projet smartcampus
N=$(aws ec2 describe-instances --region "$REGION" \
      --filters "Name=tag:project,Values=smartcampus" \
      --query "Reservations[].Instances[].InstanceId" --output text | wc -w)
check "instances EC2 du projet : ${N}" "$([ "$N" -eq 0 ] && echo 0 || echo 1)"

# Piles CloudFormation eksctl du cluster
N=$(aws cloudformation describe-stacks --region "$REGION" \
      --stack-status-filter CREATE_COMPLETE UPDATE_COMPLETE DELETE_FAILED \
      --query "Stacks[?contains(StackName,'eksctl-smartcampus')].StackName" \
      --output text 2>/dev/null | wc -w)
check "piles CloudFormation eksctl-smartcampus* : ${N}" "$([ "$N" -eq 0 ] && echo 0 || echo 1)"

# Load balancers (NLB/ALB)
N=$(aws elbv2 describe-load-balancers --region "$REGION" \
      --query "LoadBalancers[?contains(LoadBalancerName,'k8s-smartcampus') || contains(LoadBalancerName,'smartcampus')].LoadBalancerName" \
      --output text 2>/dev/null | wc -w)
check "load balancers v2 restants : ${N}" "$([ "$N" -eq 0 ] && echo 0 || echo 1)"

# Load balancers classiques éventuels
N=$(aws elb describe-load-balancers --region "$REGION" \
      --query "LoadBalancerDescriptions[?contains(LoadBalancerName,'smartcampus')].LoadBalancerName" \
      --output text 2>/dev/null | wc -w)
check "load balancers classiques : ${N}" "$([ "$N" -eq 0 ] && echo 0 || echo 1)"

# Volumes EBS restants (les PVC du projet portent le tag kubernetes créé par le CSI)
N=$(aws ec2 describe-volumes --region "$REGION" \
      --filters "Name=tag:kubernetes.io/created-for/pvc/namespace,Values=smartcampus" \
      --query "Volumes[].VolumeId" --output text 2>/dev/null | wc -w)
check "volumes EBS des PVC smartcampus : ${N}" "$([ "$N" -eq 0 ] && echo 0 || echo 1)"

# Snapshots éventuels du projet
N=$(aws ec2 describe-snapshots --region "$REGION" --owner-ids self \
      --filters "Name=tag:project,Values=smartcampus" \
      --query "Snapshots[].SnapshotId" --output text 2>/dev/null | wc -w)
check "snapshots EBS du projet : ${N}" "$([ "$N" -eq 0 ] && echo 0 || echo 1)"

# ECR : information seulement (coût faible), pas bloquant
ECR=$(aws ecr describe-repositories --region "$REGION" \
      --query "repositories[?starts_with(repositoryName,'smartcampus/')].repositoryName" \
      --output text 2>/dev/null | wc -w)
echo "[INFO]  dépôts ECR smartcampus/* conservés : ${ECR} (images des builds ; suppression libre)"

if [ "$FAIL" -eq 0 ]; then
    echo "VERIFICATION : rien de facturable ne reste (hors ECR)."
    echo "Relever le crédit restant du laboratoire, puis End Lab."
else
    echo "VERIFICATION : des ressources restent — corriger dans la console avant End Lab."
    exit 1
fi
