#!/usr/bin/env bash
set -euo pipefail

REGION="${AWS_REGION:-us-east-1}"
SERVICES="discovery-service gateway-service auth-service scolarite-service notes-service agent-service frontend"
ACCOUNT_ID="$(aws sts get-caller-identity --query Account --output text)"

LIFECYCLE='{"rules":[{"rulePriority":1,"description":"Garder les 5 dernieres images","selection":{"tagStatus":"any","countType":"imageCountMoreThan","countNumber":5},"action":{"type":"expire"}}]}'

for s in $SERVICES; do
  aws ecr describe-repositories --repository-names "smartcampus/$s" --region "$REGION" >/dev/null 2>&1 \
    || aws ecr create-repository --repository-name "smartcampus/$s" --region "$REGION" \
         --image-tag-mutability IMMUTABLE \
         --image-scanning-configuration scanOnPush=true >/dev/null
  aws ecr put-lifecycle-policy --repository-name "smartcampus/$s" --region "$REGION" \
    --lifecycle-policy-text "$LIFECYCLE" >/dev/null
  echo "OK  smartcampus/$s"
done

echo "Registre : ${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com"
