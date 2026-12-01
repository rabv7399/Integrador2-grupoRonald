# Semana 14: gestión completa de incidentes

Rama aislada: `feature/semana14-ciclo-vida-incidentes`. No cambia la rama main ni Render.

## Niveles y responsables
- Nivel 1: Mesa de ayuda (recepción, clasificación, primera atención).
- Nivel 2: Especialista infraestructura (servidores y base de datos).
- Nivel 3: Equipo de desarrollo (Java, reglas de negocio y correcciones de aplicación).

Los responsables son **equipos de soporte** (niveles N1, N2 y N3); se asignan al ticket y el operador autenticado queda identificado en el historial. Además, el perfil local opcional `s14-gestion-local` crea tres cuentas de operador, una por nivel, **solo si todavía no existen**. No se publican contraseñas en el repositorio.

## Flujo
- Abierto → En Diagnóstico: asignar responsable y documentar diagnóstico inicial.
- En Diagnóstico → Resuelto: describir solución aplicada y verificación.
- Resuelto → Cerrado: confirmar atención y registrar cierre.
- Resuelto → En Diagnóstico y Cerrado → En Diagnóstico: reapertura documentada si persiste o reaparece el problema.
- No se permite saltar directo de Abierto a Cerrado.

## Endpoints
- `GET /api/incidentes/responsables`: catálogo de nivel 1, 2 y 3.
- `PUT /api/incidentes/{id}/gestion`: cuerpo `{"estado":"En Diagnóstico","responsableId":1,"observacion":"Se inicia revisión de logs"}`.
- `GET /api/incidentes/{id}/historial`: trazabilidad.
- Se mantienen los endpoints originales de creación/listado.

## Migración (solo laboratorio local)
Respalde antes de modificar la base; ejecute `backend/database/semana14_gestion_incidentes.sql` contra `delicias_s14`. La migración crea únicamente `historial_ticket`; conserva `ticket`, `estado_ticket`, `prioridad`, `asignado_a`, usuarios y sus registros.

En PowerShell configure `DB_URL=jdbc:mysql://127.0.0.1:3307/delicias_s14`, `DB_USER=root`, `DB_PASSWORD` (por lectura segura), `PORT=8082`, `DDL_AUTO=validate`, `JWT_SECRET` aleatorio robusto. En una consola abierta en `backend` ejecute `.\\mvnw.cmd spring-boot:run`. No reutilice claves de laboratorio en producción.

## Evidencias
Registrar un ticket, ponerlo En Diagnóstico asignando un nivel, resolverlo, cerrarlo y consultar historial. Tomar capturas del formulario, estado actual e historial, junto con una consulta SQL de `ticket` y `historial_ticket`.

**Nota:** cambios preparados para validación local; no confundir código en GitHub con pruebas ejecutadas. No desplegar en Render antes de revisar la configuración y seguridad.

## Cuentas de prueba por nivel (exclusivas del equipo local)

Active `SPRING_PROFILES_ACTIVE=s14-gestion-local` y configure una contraseña temporal de al menos diez caracteres mediante la variable de entorno `S14_SUPPORT_PASSWORD`. Se crearán exclusivamente en la base local, sin modificar cuentas preexistentes:
- `soporte.n1@delicias.local` — Mesa de ayuda.
- `soporte.n2@delicias.local` — Especialista infraestructura.
- `soporte.n3@delicias.local` — Equipo de desarrollo.

En Windows PowerShell:
```powershell
$env:SPRING_PROFILES_ACTIVE = "s14-gestion-local"
$claveTemporal = Read-Host "Clave temporal para las tres cuentas locales" -AsSecureString
$env:S14_SUPPORT_PASSWORD = [System.Net.NetworkCredential]::new("", $claveTemporal).Password
```

Las tres cuentas usan el rol técnico `OPERADOR` establecido en el sistema existente; **no hay una restricción de autorización por nivel N1/N2/N3**. El nivel se documenta mediante la asignación del ticket. Para uso real se recomienda separación de privilegios, contraseñas distintas y rotación después del laboratorio.
