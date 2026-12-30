## Lancer avec Docker Compose

1. `cp .env.example .env` puis renseigner `DB_PASSWORD`, `JWT_SECRET` (Base64, 256 bits minimum), `GEMINI_API_KEY`.
2. Construire : `docker compose build`
3. Démarrer : `docker compose up -d`
4. Vérifier : `docker compose ps` (tous les services `healthy`, environ 3 minutes)
5. Ouvrir http://localhost:3000 (Eureka : http://localhost:8761)
6. Arrêter : `docker compose down` (données conservées) ou `docker compose down -v` (données supprimées)

## Diagnostiquer un service qui échoue au démarrage

1. `docker compose ps` : repérer le service `unhealthy`, `restarting` ou `exited`.
2. `docker compose logs --tail=50 <service>` : lire l'erreur (variable manquante, base injoignable, port occupé).
3. `docker inspect --format '{{json .State.Health}}' <conteneur>` : résultat des derniers healthchecks.
4. `docker compose exec <service> sh` : tester depuis l'intérieur du conteneur.
5. `docker stats --no-stream` : repérer un manque de mémoire (code de sortie 137).
6. Corriger, puis `docker compose up -d --build <service>`.

## Persistance des données

Les données PostgreSQL sont dans le volume nommé `pgdata`. Elles survivent à `docker compose down`
et sont supprimées par `docker compose down -v`.
