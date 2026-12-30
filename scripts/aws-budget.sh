#!/usr/bin/env bash
# ------------------------------------------------------------------
# aws-budget.sh — créer un budget AWS et une notification e-mail.
#
# Usage : bash scripts/aws-budget.sh mon@email.example [montant_usd]
#
# Contraintes du Learner Lab :
#   - identifiants temporaires : AWS_SESSION_TOKEN exporté obligatoire ;
#   - AWS Budgets est souvent REFUSÉ (AccessDenied) car le rôle
#     LabRole n'a pas les droits budgets:*. Dans ce cas le script se
#     termine PROPREMENT (exit 0) et rappelle l'alternative : relever
#     le compteur de crédit du laboratoire (capture d'écran).
# ------------------------------------------------------------------
set -euo pipefail

EMAIL="${1:?usage : aws-budget.sh <email> [montant_usd]}"
AMOUNT="${2:-10}"
REGION="${AWS_REGION:-us-east-1}"

# Identifiants présents ?
if [ -z "${AWS_SESSION_TOKEN:-}" ]; then
    echo "ATTENTION : AWS_SESSION_TOKEN absent — identifiants du labo incomplets."
fi

ACCOUNT_ID=$(aws sts get-caller-identity \
    --region "$REGION" --query Account --output text)
echo "Compte : ${ACCOUNT_ID} — budget ${AMOUNT} USD, alerte à ${EMAIL}"

BUDGET_NAME="smartcampus-budget"

# 1) Création du budget mensuel
cat > /tmp/smartcampus-budget.json <<JSON
{
  "BudgetName": "${BUDGET_NAME}",
  "BudgetLimit": { "Amount": "${AMOUNT}", "Unit": "USD" },
  "TimeUnit": "MONTHLY",
  "BudgetType": "COST",
  "CostTypes": {
    "IncludeTax": true,
    "IncludeSupport": true,
    "IncludeSubscription": true,
    "UseAmortized": false,
    "UseBlended": false
  }
}
JSON

if aws budgets create-budget \
      --account-id "$ACCOUNT_ID" \
      --region us-east-1 \
      --cli-input-json file:///tmp/smartcampus-budget.json 2>/tmp/budget-err.txt; then
    echo "Budget créé."
else
    echo "Budget NON créé. Erreur :"
    cat /tmp/budget-err.txt
    echo
    echo "Repli officiel (attendu dans le laboratoire) :"
    echo "  - relever le compteur de crédit du Learner Lab avant/après la séance ;"
    echo "  - conserver la capture de l'erreur AccessDenied pour le rapport (docs/costs.md)."
    exit 0
fi

# 2) Notification à 80 % du budget
cat > /tmp/smartcampus-notification.json <<JSON
{
  "NotificationType": "ACTUAL",
  "ComparisonOperator": "GREATER_THAN",
  "Threshold": 80,
  "ThresholdType": "PERCENTAGE",
  "NotificationState": "OK"
}
JSON

if aws budgets create-notification \
      --account-id "$ACCOUNT_ID" --budget-name "$BUDGET_NAME" \
      --region us-east-1 \
      --cli-input-json file:///tmp/smartcampus-notification.json \
      --subscribers SubscriptionType=EMAIL,Address="${EMAIL}" 2>/dev/null; then
    echo "Notification e-mail créée (80 % du budget)."
else
    echo "Notification NON créée (droits budgets manquants)."
    echo "Repli : compteur de crédit du laboratoire + capture (docs/costs.md)."
fi

exit 0
