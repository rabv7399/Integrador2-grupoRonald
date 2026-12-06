# Delicias Peruanas — Registros de revisión individual de Sprints 1 a 6

**Fecha de consolidación documental:** 05/12/2026 (Perú).  
**Responsable:** Ronald Albert Bustamante Villanueva.  
**Modalidad:** proyecto individual; revisión documental retrospectiva.  
**Alcance:** planificación, documentación y registros técnicos hasta la fecha indicada.

> Estos registros NO son constancias de reuniones de equipo realizadas en las fechas de cada Sprint. Se han elaborado a partir de fuentes existentes para mantener trazabilidad. Los períodos previstos, las retrospectivas anteriores y las fechas comprobadas de GitHub pueden no coincidir. No se inventan convocatorias, asistentes, firmas, acuerdos colectivos, aprobaciones ni métricas.

## Matriz de cronología y estado documental

| Sprint | Período previsto | Fuente/revisión previa | Evidencia de reunión contemporánea |
|---|---|---|---|
| 1 | 25/08/2026–05/09/2026 | 11/09/2026–30/09/2026 en la retrospectiva de pedidos e inventario | No acreditada |
| 2 | 06/09/2026–30/09/2026 | 01/10/2026–15/10/2026 en la retrospectiva de mesas y usuarios | No acreditada |
| 3 | 01/10/2026–31/10/2026 | Sin acta específica de reunión o cierre localizada. | No acreditada |
| 4 | 01/11/2026–10/11/2026 | La retrospectiva titulada Sprint 4 fue incluida en un documento fechado 07/10/2026. | No acreditada |
| 5 | 11/11/2026–25/11/2026 | Sin acta específica de reunión o cierre localizada. | No acreditada |
| 6 | 26/11/2026–10/12/2026 | Existe una revisión anterior denominada «Sprint 6» sobre actividades 02–04/11/2026; no corresponde al período general de este registro. | No acreditada |

## Registros individuales

### Sprint 1 — Requerimientos y organización inicial

- **Período previsto:** 25/08/2026–05/09/2026
- **Contraste documental:** 11/09/2026–30/09/2026 en la retrospectiva de pedidos e inventario
- **Tipo de registro:** Retrospectiva previa documentada; consolidación de evidencia
- **Responsable de la revisión documental:** Ronald Albert Bustamante Villanueva.
- **Objetivo de referencia:** Identificar necesidades del restaurante, organizar requisitos funcionales, historias de usuario y alcance del sistema. La retrospectiva alternativa asocia a este Sprint la priorización de pedidos e inventario.

**Hechos y documentos disponibles**

- Se documentaron entrevistas a cuatro perfiles: administración, atención, cocina y cliente; se definieron necesidades de pedidos, menú, inventario, reservas y reportes.
- Se elaboraron un Product Backlog, historias de usuario, cronograma general y primeros prototipos de interacción.
- La retrospectiva existente plantea problemas de seguimiento y correspondencia entre tareas, Gantt y SRS; no se constata una reunión colectiva ni un acta contemporánea independiente.

**Resultado con alcance acreditado**

Alcance funcional y artefactos de planificación documentados. No se atribuye a este período la terminación comprobada de pedidos e inventario.

**Impedimentos y limitaciones**

El documento inicial utiliza dos períodos distintos para el mismo número de Sprint y menciona reparto de tareas entre integrantes pese al desarrollo individual; conservar el contraste sin inferir una reprogramación aprobada.

**Acción de seguimiento derivada de la revisión**

Mantener vínculos entre requisitos, historias de usuario y tareas; separar estado planificado de implementación verificada.

**Fuentes de trazabilidad**

- Planificación y retrospectiva del proyecto inicial, apartados 3.2.4–3.2.7 y 7.2.
- https://github.com/rabv7399/Integrador2-grupoRonald/issues/1
- https://rabv7399s-team.monday.com/boards/18442908595

### Sprint 2 — Arquitectura y definición de módulos

- **Período previsto:** 06/09/2026–30/09/2026
- **Contraste documental:** 01/10/2026–15/10/2026 en la retrospectiva de mesas y usuarios
- **Tipo de registro:** Retrospectiva previa documentada; consolidación de evidencia
- **Responsable de la revisión documental:** Ronald Albert Bustamante Villanueva.
- **Objetivo de referencia:** Definir la arquitectura del sistema y desarrollar progresivamente los módulos priorizados. La planificación general incluye pedidos e inventario; la retrospectiva alternativa incorpora mesas y usuarios.

**Hechos y documentos disponibles**

- Se establecieron módulos, responsabilidades y separación prevista de la interfaz, lógica de negocio y persistencia.
- La retrospectiva previa registra trabajo sobre RF02 (usuarios) y RF06 (mesas), y señala la necesidad de validar accesos y estados antes de integrar.
- Se propuso actualizar tareas, usar ramas y Pull Requests y vincular problemas con GitHub Issues; tales propuestas no prueban que cada reunión o control se ejecutara dentro de esas fechas.

**Resultado con alcance acreditado**

Diseño general, necesidades por módulo y acciones de mejora identificadas; el cumplimiento funcional exacto en las fechas no puede fijarse con la evidencia recuperada.

**Impedimentos y limitaciones**

Las fechas y el alcance no coinciden exactamente entre la tabla general y las retrospectivas. La documentación antigua menciona trabajo en equipo aunque el responsable del proyecto fue individual.

**Acción de seguimiento derivada de la revisión**

Verificar permisos de usuarios y reglas de disponibilidad de mesas mediante pruebas antes de clasificar módulos como finalizados.

**Fuentes de trazabilidad**

- Planificación y retrospectiva del proyecto inicial, apartados 3.2.6 y 7.3.
- https://github.com/rabv7399/Integrador2-grupoRonald/issues/2
- https://github.com/rabv7399/Integrador2-grupoRonald/issues/3
- https://rabv7399s-team.monday.com/boards/18442908595

### Sprint 3 — Persistencia, seguridad y ampliación funcional

- **Período previsto:** 01/10/2026–31/10/2026
- **Contraste documental:** Sin acta específica de reunión o cierre localizada.
- **Tipo de registro:** Reconstrucción retrospectiva por entregables técnicos
- **Responsable de la revisión documental:** Ronald Albert Bustamante Villanueva.
- **Objetivo de referencia:** Ampliar mesas, usuarios y ventas y consolidar la persistencia de datos y la seguridad técnica de la aplicación.

**Hechos y documentos disponibles**

- La documentación técnica de octubre describe un backend Java 21 con Spring Boot, controladores REST, servicios, repositorios JPA/Hibernate y MySQL 8.4.
- Se documentaron JWT, BCrypt, autorización por roles, CORS restringido, pruebas JUnit/Mockito/MockMvc y validaciones HTTP en Postman.
- También existe una primera versión desplegada mediante Docker y Render con base MySQL Aiven; se verificaron autenticación y una reserva de prueba en el momento documentado.

**Resultado con alcance acreditado**

Disponibles evidencias técnicas de persistencia, seguridad y despliegue asociadas a esa etapa del proyecto; no se certifica la conclusión formal de un Sprint 3 en una fecha concreta.

**Impedimentos y limitaciones**

El registro técnico no constituye acta independiente del Sprint 3. El estado publicado de la versión histórica no demuestra que ramas posteriores hayan sido fusionadas a main.

**Acción de seguimiento derivada de la revisión**

Relacionar pruebas con commits y mantener por separado las versiones locales, las ramas remotas y la versión productiva.

**Fuentes de trazabilidad**

- Documento técnico de backend y despliegue, secciones 2–5.
- https://github.com/rabv7399/Integrador2-grupoRonald
- https://github.com/rabv7399/Integrador2-grupoRonald/pulls
- https://rabv7399s-team.monday.com/boards/18442908595

### Sprint 4 — Integración, despliegue y validación técnica

- **Período previsto:** 01/11/2026–10/11/2026
- **Contraste documental:** La retrospectiva titulada Sprint 4 fue incluida en un documento fechado 07/10/2026.
- **Tipo de registro:** Retrospectiva previa documentada y contraste de fechas
- **Responsable de la revisión documental:** Ronald Albert Bustamante Villanueva.
- **Objetivo de referencia:** Integrar componentes, asegurar acceso a datos, ejecutar pruebas y dejar una versión verificable de backend y despliegue.

**Hechos y documentos disponibles**

- La retrospectiva existente registra integración con MySQL Aiven, JWT/BCrypt/RBAC, pruebas automatizadas y API, Docker y una versión V1 pública en Render.
- Se identificaron impedimentos vinculados con ingeniería inversa MySQL 8.4, JWT, distinción 401/403, latencia remota y arranque en frío de Render.
- En GitHub consta integración de CI mediante PR #39 (03/11/2026) y documentación OpenAPI/JWT mediante PR #62 (04/11/2026).

**Resultado con alcance acreditado**

Se acredita integración técnica y gestión de impedimentos; el rótulo «Sprint 4» del documento previo no es prueba de que el evento se realizara en el período general previsto.

**Impedimentos y limitaciones**

Quedan asuntos históricamente pendientes de frontend con API pública y monitoreo. El issue #14 de retrospectiva permanece abierto en el historial consultado.

**Acción de seguimiento derivada de la revisión**

Mantener una definición de terminado con prueba reproducible, commit/PR asociado, respuesta HTTP y despliegue confirmado cuando corresponda.

**Fuentes de trazabilidad**

- Documento técnico de arquitectura, despliegue y retrospectiva, sección 6.
- https://github.com/rabv7399/Integrador2-grupoRonald/pull/39
- https://github.com/rabv7399/Integrador2-grupoRonald/pull/62
- https://github.com/rabv7399/Integrador2-grupoRonald/issues/14

### Sprint 5 — Pruebas, control de cambios y gestión del servicio

- **Período previsto:** 11/11/2026–25/11/2026
- **Contraste documental:** Sin acta específica de reunión o cierre localizada.
- **Tipo de registro:** Reconstrucción retrospectiva con evidencias de trabajo
- **Responsable de la revisión documental:** Ronald Albert Bustamante Villanueva.
- **Objetivo de referencia:** Fortalecer pruebas unitarias, integración funcional, validación por usuario, observabilidad y operación del servicio.

**Hechos y documentos disponibles**

- Se dispone de documentación de solicitudes, cambios, capacidad y rendimiento desarrollada durante la evolución del proyecto, sin atribuir todos sus registros al período del Sprint 5.
- La rama feature/soa-apf3-operacion-restaurante muestra una revisión remota del 21/11/2026 en horario de Perú (22/11 UTC) relativa a la documentación BPM/B2B; la existencia de la rama no acredita integración en main.
- Los experimentos posteriores del sistema local y del laboratorio aportan evidencia funcional, pero no se trasladan artificialmente a este período.

**Resultado con alcance acreditado**

Existe continuidad técnica y documental hacia las pruebas integradas. No se puede asignar un cierre formal ni una reunión concreta del Sprint 5 con los registros examinados.

**Impedimentos y limitaciones**

No se recuperó un acta fechada del Sprint 5 ni un conjunto completo de resultados contemporáneos de usuario. Es importante distinguir el plan inicial de los datos de ejecución posteriores.

**Acción de seguimiento derivada de la revisión**

Conservar reportes de prueba con fecha, entorno, requisitos, resultado y evidencia; evitar cerrar issues por equivalencia con una prueba local distinta.

**Fuentes de trazabilidad**

- Planificación original del proyecto y documentación de gestión del servicio.
- https://github.com/rabv7399/Integrador2-grupoRonald/tree/feature/soa-apf3-operacion-restaurante
- https://github.com/rabv7399/Integrador2-grupoRonald/issues/40
- https://github.com/rabv7399/Integrador2-grupoRonald/issues/43

### Sprint 6 — Validación integrada, continuidad y cierre documental

- **Período previsto:** 26/11/2026–10/12/2026
- **Contraste documental:** Existe una revisión anterior denominada «Sprint 6» sobre actividades 02–04/11/2026; no corresponde al período general de este registro.
- **Tipo de registro:** Revisión de estado al 05/12/2026; Sprint todavía dentro de su período planificado
- **Responsable de la revisión documental:** Ronald Albert Bustamante Villanueva.
- **Objetivo de referencia:** Consolidar la demostración funcional, las pruebas de seguridad y escalabilidad, recuperación, soporte e informe y manual del sistema.

**Hechos y documentos disponibles**

- En el laboratorio local se documentó el pedido 2, la transición Cocina LISTO → Mozo ENTREGADO, el cobro POS S/26,00 y la consulta MySQL con PAGADO.
- Se comprobó HTTP 401 sin JWT y HTTP 403 para un perfil sin permiso de acceso a reclamos comerciales; el incidente simulado INC-000003 llegó a Cerrado con historial.
- En escalabilidad: Nginx 5/5, k6 20 VU con 100/100 HTTP 200, 6 solicitudes/s durante 60 s con 360/360 HTTP 200 y 20/20 tras detener API1.
- Se restauró un respaldo cifrado concreto en MySQL temporal: 5 tablas, 10 registros, integridad de productos/categorías y posterior eliminación del contenedor.
- La rama feature/canales-reclamos-y-soporte registra actualización remota el 05/12/2026; main permanece en SHA 2259c3d5, fechado 07/11/2026. El trabajo reciente no se considera integrado en main.

**Resultado con alcance acreditado**

Las principales pruebas locales de validación y continuidad presentan resultados positivos. El cierre formal del Sprint 6 y el del proyecto no pueden declararse terminados al 05/12 si su período planificado finaliza el 10/12.

**Impedimentos y limitaciones**

Persisten binlogs deshabilitados, HA no integral, operaciones de rendimiento exclusivamente GET, archivos de captura aún no adjuntados en Monday y algunos issues abiertos.

**Acción de seguimiento derivada de la revisión**

Completar entrega y anexos; cotejar HEAD de la carpeta local con rama remota; revisar PR e issues antes de fusionar cambios; confirmar demo en vivo y acta de cierre solo cuando ocurra.

**Fuentes de trazabilidad**

- https://github.com/rabv7399/Integrador2-grupoRonald/tree/feature/canales-reclamos-y-soporte
- https://github.com/rabv7399/Integrador2-grupoRonald/commit/2259c3d5f6d396974f3be3b91350b21dbd769984
- https://rabv7399s-team.monday.com/boards/18442908595

## Estado del repositorio y del tablero (05/12/2026)

- GitHub, `main`: `2259c3d5f6d396974f3be3b91350b21dbd769984` (07/11/2026 UTC).
- GitHub, `feature/canales-reclamos-y-soporte`: `825eaf0926477dedff8ec4b7afd46fd345949b3c` (05/12/2026 UTC).
- GitHub, `feature/soa-apf3-operacion-restaurante`: `ae0a989aa2a5ad5b91105fb213a2677f7a7c60cc` (22/11/2026 UTC).
- Monday: tablero retrospectivo con 23 actividades antes de añadir estos registros. No constituye prueba de ceremonias Scrum anteriores.
- No hay acceso directo a la carpeta Windows del usuario; por tanto, no se puede verificar que su último código local coincide con los SHAs remotos ni que Render publicó la misma revisión.

## Condiciones para cierre final

1. Incorporar las capturas originales al tablero o a un repositorio documental accesible.
2. Revisar issues abiertos antes de asignarles estado Cerrado.
3. Confirmar la rama local y cotejarla con GitHub, y verificar el despliegue por SHA cuando se afirme una versión publicada.
4. Mantener explícitas las limitaciones de las pruebas locales y de la política de respaldos.
5. Registrar una reunión o aprobación futura solo después de ocurrida; no retrofechar documentos.