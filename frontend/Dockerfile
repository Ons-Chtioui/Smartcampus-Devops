# ---------- Étape 1 : build Vite ----------
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN if [ -f package-lock.json ]; then npm ci; else npm install; fi
COPY . .
RUN npm run build

# ---------- Étape 2 : Nginx sans privilèges ----------
FROM nginxinc/nginx-unprivileged:1.27-alpine
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /app/dist /usr/share/nginx/html

# Adresse de la Gateway, remplacée au démarrage dans le modèle Nginx
ENV GATEWAY_URL=http://gateway-service:8887

EXPOSE 8080
