# Monitoreo local — Delicias Peruanas (Semana 15)
Esta rama es una preparación de laboratorio, **no** evidencia de ejecución.
El perfil monitoring debe habilitarse exclusivamente en local. Render y Aiven permanecen intactos.

## Prerrequisitos
Java 21, Docker Desktop, credenciales válidas de Aiven configuradas localmente como DB_URL, DB_USER y DB_PASSWORD, JWT_SECRET de prueba, y un terminal PowerShell.
No pegar secretos ni contraseñas en capturas ni commits.

## Ejecutar en Windows PowerShell
1. Clonar esta rama o cambiar a ella: `git switch semana15-observabilidad-laboratorio`.
2. En `backend`, definir las variables de entorno DB_URL, DB_USER, DB_PASSWORD, JWT_SECRET sin almacenarlas en Git.
3. Activar perfil: `$env:SPRING_PROFILES_ACTIVE="monitoring"`.
4. Ejecutar: `./mvnw.cmd spring-boot:run` (desde backend).
5. Verificar: `curl.exe -i http://localhost:9091/actuator/prometheus`. Debe devolver 200 y métricas.
6. En raíz del repositorio: `$env:GRAFANA_ADMIN_PASSWORD="una-contraseña-larga-distinta"`; `docker compose -f docker-compose.monitoring.yml up -d`.
   Para Compose, puede usar un archivo .env local NO versionado o establecer GRAFANA_ADMIN_PASSWORD en su sesión.
7. Abrir Prometheus: http://localhost:9090/targets (job proyecto_utp_api UP) y http://localhost:9090/alerts.
8. Abrir Grafana: http://localhost:3000 ; usuario admin, contraseña definida arriba. Carpeta Delicias Peruanas.
9. Generar tráfico a endpoints normales de la API con JWT de prueba. Esperar unos minutos para visualizar RPS y p95.
10. Para prueba de indisponibilidad reversible, detener **solo** backend local y comprobar alerta BackendNoDisponible luego de 2 minutos; reiniciarlo y documentar recuperación. Nunca detener Render ni alterar Aiven para simular el incidente.

## Capturas auténticas solicitadas por el docente
- Figura 1: PowerShell + /actuator/prometheus HTTP 200 (fecha y hora visibles).
- Figura 2: Prometheus Targets mostrando UP.
- Figura 3: Prometheus Alerts con reglas cargadas.
- Figura 4: Grafana dashboard completo con 4 paneles y datos reales.
- Figura 5: Fase controlada, estado alert Pending/Firing y posterior recuperación.
- Figura 6: Notificación real, solo si se conecta un webhook válido (Discord/Slack), ocultando su URL y credenciales.

No se ha conectado Discord, Slack, Jira ni GLPI: faltan credenciales/servicio del usuario.
