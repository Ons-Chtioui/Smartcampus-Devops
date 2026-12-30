{{/*
_helpers.tpl — fonctions partagées du chart spring-service
*/}}

{{/*
Nom complet de la release : <release>-spring-service, tronqué à 63 caractères.
On utilise .Release.Name directement car chaque service est installé
avec helm install <service> ./helm/spring-service -f values/<service>.yaml
*/}}
{{- define "spring-service.fullname" -}}
{{- .Release.Name | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Labels standards apposés sur toutes les ressources.
*/}}
{{- define "spring-service.labels" -}}
app.kubernetes.io/name: {{ .Release.Name }}
app.kubernetes.io/instance: {{ .Release.Name }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{/*
Selector labels (subset utilisé par matchLabels et spec.selector).
*/}}
{{- define "spring-service.selectorLabels" -}}
app.kubernetes.io/name: {{ .Release.Name }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{/*
Nom de l'image complète.
*/}}
{{- define "spring-service.image" -}}
{{ .Values.image.repository }}:{{ .Values.image.tag }}
{{- end }}
