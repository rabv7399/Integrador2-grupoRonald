# Separación de reclamos comerciales e incidentes técnicos — Delicias Peruanas

## Objetivo
La atención al cliente es responsabilidad del restaurante; los errores del
software son responsabilidad del equipo Soporte TI. Los flujos tienen rutas,
datos, autorizaciones, historiales y interfaces diferenciadas.

| Cuenta | Origen | Ruta | Bandeja de destino |
| --- | --- | --- | --- |
| CLIENTE | Centro de atención | POST /api/reclamos | Reclamos de clientes · ADMIN/SUPERVISOR |
| MOZO, COCINERO, CAJA, ADMIN, SUPERVISOR u OPERADOR | Centro de atención | POST /api/incidentes | Incidentes técnicos · SOPORTE_TI |
| SOPORTE_TI | Laboratorio 8081 | /api/incidentes | Tickets ficticios · MySQL 3312 |
| SOPORTE_TI | Restaurante local 8080 | /api/incidentes | Tickets reales de empleados · MySQL 3311 |

El cliente no puede leer ni escribir /api/incidentes. El personal técnico no
puede leer ni modificar /api/reclamos, ni siquiera si un JWT de laboratorio
añade permisos operativos ADMIN: la regla compara el rol de su cuenta persistida.
Los registros antiguos de clientes en la tabla de incidentes no se eliminan,
pero tampoco se incluyen en la bandeja técnica.

**No hay sincronización ni unión entre las dos bases.** La atención de
incidentes reales se hace en el servidor del restaurante, desde su propia sesión
SOPORTE_TI. El laboratorio presenta un enlace para abrirlo en otra pestaña;
se debe ingresar de nuevo porque los tokens no se comparten. En el servidor
real el rol técnico no tiene autorización para cobrar, modificar inventario ni
administrar productos.

## Evidencias manuales, una por una

### Prueba A. Reclamo comercial — solo en laboratorio
1. Comprobar GET http://127.0.0.1:8081/api/laboratorio/estado.
2. Abrir http://127.0.0.1:8081/ayuda/index.html como CLIENTE de prueba.
3. Confirmar el encabezado "Atención al cliente".
4. Registrar un reclamo ficticio de pedido y anotar el código REC-xxxxxx.
5. Con otra sesión de ADMIN de laboratorio, abrir
   http://127.0.0.1:8081/operacion/index.html, módulo "Reclamos de clientes".
6. Pasar el caso por "En atención", "Resuelto" y "Cerrado".
7. Volver a la cuenta CLIENTE, pulsar Seguimiento y comprobar el historial.
8. Confirmar que Soporte TI no dispone de ese módulo y que API /api/reclamos
   rechaza su acceso.

Figuras previstas: formulario cliente, código REC, bandeja comercial, historial
comercial, prueba HTTP 403 de rol técnico. **No confundir con incidentes.**

### Prueba B. Incidente técnico — solo en laboratorio
1. Iniciar sesión con una cuenta MOZO o CAJA de prueba en el centro de ayuda 8081.
2. Confirmar el encabezado "Soporte del sistema".
3. Reportar un error ficticio de un módulo: código INC-xxxxxx.
4. Iniciar sesión como soporte@delicias.local en el panel de operaciones 8081.
5. Entrar a "Incidentes técnicos" y asignar responsable.
6. Seguir el orden: Pendiente (Abierto) → En atención (En Diagnóstico) →
   Resuelto → Cerrado, con un comentario por transición.
7. Verificar historial en el panel técnico y en el seguimiento del trabajador.

Figuras previstas: solicitud del personal, bandeja técnica, responsable, pasos
de diagnóstico, respuesta, cierre e historial.

### Prueba C. Incidentes reales — solo lectura inicialmente
1. Abrir desde el laboratorio el enlace "Atender incidentes reales del
   restaurante" o abrir http://127.0.0.1:8080/operacion/index.html.
2. Iniciar sesión con la cuenta **técnica del servidor 8080**, sin
   transferir JWT desde 8081.
3. Abrir "Incidentes técnicos". Deben figurar únicamente incidencias
   de empleados realmente registradas en la base local del restaurante.
4. Verificar que los tickets ficticios de 8081 NO aparecen.
5. No crear, modificar, cerrar ni borrar órdenes, ventas, inventario o
   reclamos comerciales. El soporte del sistema real solo gestiona incidentes.

El acceso a incidencias reales depende de que el servidor 8080 esté levantado
y la cuenta técnica exista allí. Tener cuenta en 8081 no implica haber iniciado
sesión en 8080.

## SQL de comprobación (solo lectura)

**Laboratorio (MySQL 3312, delicias_laboratorio):**

```sql
SELECT r.codigo,r.usuario_reporta,r.motivo,r.estado,r.fecha_registro
FROM reclamo_cliente r ORDER BY r.id DESC LIMIT 10;

SELECT h.reclamo_id,h.estado_anterior,h.estado_nuevo,h.comentario,
       h.realizado_por,h.fecha_cambio
FROM historial_reclamo h ORDER BY h.id DESC LIMIT 20;

SELECT t.codigo,t.usuario_reporta,e.nombre_estado,t.fecha_registro
FROM ticket t JOIN estado_ticket e ON e.id=t.estado_id
ORDER BY t.id DESC LIMIT 10;

SELECT h.ticket_id,h.estado_anterior,h.estado_nuevo,h.comentario,
       h.realizado_por,h.fecha_cambio
FROM historial_ticket h ORDER BY h.id DESC LIMIT 20;
```

**Restaurante (MySQL 3311, delicias_peruanas):** ejecutar solo
`SELECT` equivalentes y comprobar que no aparecen los nuevos códigos
REC/INC de prueba del laboratorio.

## Límite de la evidencia

La aprobación de JUnit/MockMvc valida rutas y permisos en base H2 temporal;
no significa que se hayan verificado las capturas del navegador o la ausencia
de cambios en la instalación real. Completar cada registro con fecha, código,
URL, rol, resultado HTTP y captura auténtica del frontend.

No usar estos datos simulados como evidencias de reclamaciones reales de
clientes ni de fallas reales del servicio del restaurante.
