#!/usr/bin/env bash
# ------------------------------------------------------------------
# set-account-id.sh — substituer l'identifiant de compte AWS dans les
# fichiers qui portent le marqueur __ACCOUNT_ID__ (eks/cluster.yaml).
#
# À lancer soi-même au début de la séance de création du cluster.
# Ordre de résolution de l'identifiant :
#   1. variable ACCOUNT_ID déjà exportée ;
#   2. sinon aws sts get-caller-identity (identifiants temporaires du
#      laboratoire : AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY et
#      AWS_SESSION_TOKEN exportés, région us-east-1).
# ------------------------------------------------------------------
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

if [ -z "${ACCOUNT_ID:-}" ]; then
    echo "ACCOUNT_ID absent : interrogation de aws sts get-caller-identity"
    ACCOUNT_ID=$(aws sts get-caller-identity \
        --region "${AWS_REGION:-us-east-1}" \
        --query Account --output text)
fi
echo "Identifiant de compte : ${ACCOUNT_ID}"

# Fichiers portant le marqueur
FILES=$(grep -rl "__ACCOUNT_ID__" "$ROOT/eks" "$ROOT/argocd" "$ROOT/scripts" 2>/dev/null || true)
if [ -z "$FILES" ]; then
    echo "Aucun marqueur __ACCOUNT_ID__ à remplacer : rien à faire."
    exit 0
fi

for f in $FILES; do
    sed -i "s/__ACCOUNT_ID__/${ACCOUNT_ID}/g" "$f"
    echo "Mis à jour : ${f#"$ROOT"/}"
done

echo "Vérification : $(grep -rl "__ACCOUNT_ID__" "$ROOT/eks" "$ROOT/argocd" "$ROOT/scripts" 2>/dev/null | wc -l) marqueur(s) restant(s)."
