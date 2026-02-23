{{/*
Common labels for all resources
*/}}
{{- define "kubemanager.labels" -}}
app.kubernetes.io/managed-by: {{ .Release.Service }}
app.kubernetes.io/instance: {{ .Release.Name }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
helm.sh/chart: {{ .Chart.Name }}-{{ .Chart.Version }}
{{- end }}

{{/*
Backend service deployment template
Expects a dict with: name, svc, root
*/}}
{{- define "kubemanager.backend.deployment" -}}
apiVersion: apps/v1
kind: Deployment
metadata:
  name: {{ .name }}
  namespace: {{ .root.Release.Namespace }}
  labels:
    app: {{ .name }}
    {{- include "kubemanager.labels" .root | nindent 4 }}
spec:
  replicas: 1
  selector:
    matchLabels:
      app: {{ .name }}
  template:
    metadata:
      labels:
        app: {{ .name }}
        {{- include "kubemanager.labels" .root | nindent 8 }}
    spec:
      containers:
        - name: {{ .name }}
          image: "{{ .name }}:local"
          imagePullPolicy: {{ .root.Values.global.imagePullPolicy }}
          ports:
            - containerPort: {{ .svc.port }}
          env:
            - name: SERVER_PORT
              value: {{ .svc.port | quote }}
            - name: KM_AUTH_JWT_SECRET
              valueFrom:
                secretKeyRef:
                  name: {{ .root.Release.Name }}-secrets
                  key: jwt-secret
            {{- if .svc.needsDb }}
            - name: KM_DB_URL
              valueFrom:
                configMapKeyRef:
                  name: {{ .root.Release.Name }}-common-config
                  key: KM_DB_URL
            - name: KM_DB_USERNAME
              valueFrom:
                secretKeyRef:
                  name: {{ .root.Release.Name }}-secrets
                  key: db-username
            - name: KM_DB_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: {{ .root.Release.Name }}-secrets
                  key: db-password
            {{- end }}
            {{- if .svc.needsRedis }}
            - name: KM_REDIS_HOST
              valueFrom:
                configMapKeyRef:
                  name: {{ .root.Release.Name }}-common-config
                  key: KM_REDIS_HOST
            - name: KM_REDIS_PORT
              valueFrom:
                configMapKeyRef:
                  name: {{ .root.Release.Name }}-common-config
                  key: KM_REDIS_PORT
            {{- end }}
            {{- if .svc.needsKafka }}
            - name: SPRING_KAFKA_BOOTSTRAP_SERVERS
              valueFrom:
                configMapKeyRef:
                  name: {{ .root.Release.Name }}-common-config
                  key: SPRING_KAFKA_BOOTSTRAP_SERVERS
            {{- end }}
            {{- range $key, $val := .svc.extraEnv }}
            - name: {{ $key }}
              value: {{ $val | quote }}
            {{- end }}
          startupProbe:
            httpGet:
              path: /actuator/health
              port: {{ .svc.port }}
            failureThreshold: 20
            periodSeconds: 5
          readinessProbe:
            httpGet:
              path: /actuator/health
              port: {{ .svc.port }}
            initialDelaySeconds: 5
            periodSeconds: 10
          livenessProbe:
            httpGet:
              path: /actuator/health
              port: {{ .svc.port }}
            initialDelaySeconds: 30
            periodSeconds: 15
          resources:
            {{- toYaml .svc.resources | nindent 12 }}
{{- end }}

{{/*
Backend service Service template
Expects a dict with: name, svc, root
*/}}
{{- define "kubemanager.backend.service" -}}
apiVersion: v1
kind: Service
metadata:
  name: {{ .name }}
  namespace: {{ .root.Release.Namespace }}
  labels:
    app: {{ .name }}
    {{- include "kubemanager.labels" .root | nindent 4 }}
spec:
  type: ClusterIP
  selector:
    app: {{ .name }}
  ports:
    - port: {{ .svc.port }}
      targetPort: {{ .svc.port }}
      protocol: TCP
{{- end }}
