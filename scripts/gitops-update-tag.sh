#!/usr/bin/env bash
# ------------------------------------------------------------------
# gitops-update-tag.sh — exécuté par l'étape GitOps du Jenkinsfile.
#
# Rôle : après le push des images sur ECR, mettre à jour dans Git les
# fichiers de valeurs Helm (image.repository / image.tag) des services
# qui viennent d'être construits, puis pousser le commit sur main.
# ArgoCD (auto-sync) détecte le commit et déploie la nouvelle version.
#
# Variables d'environnement attendues :
#   SERVICES    liste des services construits (ex. "auth-service frontend")
#   IMAGE_TAG    tag immuable <build>-<sha7>
#   REGISTRY     <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com
#   GIT_REMOTE   https://github.com/Ons-Chtioui/Smartcampus-Devops.git
#   GIT_TOKEN    personal access token GitHub (droit push sur le dépôt)
#   GIT_BRANCH   branche cible (défaut : main)
#   GIT_USER / GIT_EMAIL — identité du commit
# ------------------------------------------------------------------
set -euo pipefail

: "${SERVICES:?SERVICES manquant}"
: "${IMAGE_TAG:?IMAGE_TAG manquant}"
: "${REGISTRY:?REGISTRY manquant}"
: "${GIT_REMOTE:?GIT_REMOTE manquant}"
GIT_BRANCH="${GIT_BRANCH:-main}"
GIT_USER="${GIT_USER:-jenkins-ci}"
GIT_EMAIL="${GIT_EMAIL:-jenkins-ci@example.com}"

# 1. Mise à jour des fichiers de valeurs Helm
for s in ${SERVICES}; do
    if [ "$s" = "frontend" ]; then
        f="helm/frontend/values.yaml"
    else
        f="helm/spring-service/values/${s}.yaml"
    fi
    if [ ! -f "$f" ]; then
        echo "gitops: fichier de valeurs introuvable : $f" >&2
        exit 1
    fi
    repo="${REGISTRY}/smartcampus/${s}"
    # On ne remplace que les lignes repository:/tag: du bloc image
    # (elles n'existent nulle part ailleurs dans ces fichiers).
    sed -i -E \
        -e "s|^([[:space:]]*)repository:.*$|\1repository: ${repo}|" \
        -e "s|^([[:space:]]*)tag:.*$|\1tag: \"${IMAGE_TAG}\"|" \
        "$f"
    echo "gitops: $f -> ${repo}:${IMAGE_TAG}"
done

# 2. Commit des modifications (aucun commit si rien n'a changé)
git config user.name  "${GIT_USER}"
git config user.email "${GIT_EMAIL}"
git add helm/frontend/values.yaml helm/spring-service/values/*.yaml
if git diff --cached --quiet; then
    echo "gitops: rien à committer (tags déjà à jour)"
    exit 0
fi
git commit -m "ci(gitops): deploiement des images ${IMAGE_TAG}

Services : ${SERVICES}
Commit applicatif : automatiquement reference par le tag."

# 3. Récupérer d'éventuels commits distants avant de pousser (rebase),
#    puis pousser sur la branche, authentifié par le token (jamais affiché)
PUSH_URL=$(printf '%s' "$GIT_REMOTE" | sed "s|https://github.com|https://x-access-token:${GIT_TOKEN}@github.com|")
git pull --rebase "${PUSH_URL}" "${GIT_BRANCH}"
git push "${PUSH_URL}" "HEAD:${GIT_BRANCH}"
echo "gitops: commit poussé, ArgoCD synchronisera les Applications."
