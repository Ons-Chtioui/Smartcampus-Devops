#!/usr/bin/env bash
# Déploiement sur le Kubernetes local (Docker Desktop). À lancer depuis la racine du projet.
set -euo pipefail

[ -f .env ] || { echo "Fichier .env introuvable"; exit 1; }

kubectl apply -f k8s/00-namespace.yaml
kubectl apply -f k8s/01-configmap.yaml
kubectl create secret generic smartcampus-secrets -n smartcampus --from-env-file=.env \
  --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/
kubectl get pods -n smartcampus
