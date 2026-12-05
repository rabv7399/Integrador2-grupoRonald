# Laboratorio de Soporte TI · Delicias Peruanas

## Objetivo
Comprobar los procesos reales de pedidos, cocina, caja, inventario, reservas y control de acceso sin crear ventas, consumos ni cambios de inventario en el restaurante. **El laboratorio es una segunda instancia del mismo código**, no una simulación de pantallas con respuestas fijas.

| Uso | Backend | MySQL | Almacenamiento |
|---|---|---|---|
| Restaurante local | \`localhost:8080\` | \`127.0.0.1:3311/delicias_peruanas\` | Volumen existente del restaurante |
| Laboratorio técnico | \`127.0.0.1:8081\` | \`127.0.0.1:3312/delicias_laboratorio\` | \`delicias_ti_lab_mysql_data\` |

Los contenedores y los volúmenes **no se comparten**. El laboratorio usa claves y JWT propios. Se prohíbe arrancar \`laboratorio\` junto con \`local\`, conectar al puerto de MySQL del restaurante o exponer el laboratorio fuera de \`127.0.0.1\`. Se comprueba antes de conectar Hibernate mediante \`LaboratorioEnvironmentGuard\`.

## Cómo iniciar en Windows
1. Ejecutar Docker Desktop; conservar la aplicación del restaurante si ya está encendida.
2. Abrir una **nueva** ventana PowerShell y ejecutar:

   \`\`\`powershell
   cd D:\Delicias_Integrado
   git branch --show-current
   git status --short
   git pull --ff-only
   powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\tools\Iniciar_Laboratorio_TI.ps1
   \`\`\`

   No se debe utilizar \`git pull\` si existen cambios locales no guardados o se está en otra rama. Detener el backend del restaurante temporalmente antes de hacer una compilación si se quiere evitar accesos simultáneos al directorio \`target\` (no es necesario detener ni borrar MySQL).

3. El script solicita dos claves de forma oculta: una para **MySQL del laboratorio y los usuarios ficticios**, otra para **Soporte TI**. Para la cuenta técnica local puede elegirse la clave acordada en la sesión; no hay contraseñas incorporadas al repositorio. **No se modifican contraseñas que ya existan** en una instalación reutilizada.
4. Abrir \`http://localhost:8081/laboratorio/index.html\`; acceder con \`soporte@delicias.local\` y la clave técnica indicada.
5. Elegir un perfil y trabajar en la interfaz auténtica. Los tokens de prueba se mantienen solo en memoria y se invalidan al reiniciar el laboratorio porque se crea una clave JWT nueva.

## Prueba guiada: una venta ficticia completa
1. **Mozo:** seleccionar Mesa 1, registrar un pedido de Ají de Gallina y confirmar. Anotar el identificador generado en el laboratorio.
2. **Cocinero:** consultar las comandas y marcar el plato como **LISTO**.
3. **Mozo:** volver a su vista y marcar **ENTREGADO**.
4. **Caja:** registrar el cobro **solo ficticio**, verificar el pedido y el resumen diario. El comprobante de prueba no es tributario.
5. **Supervisor:** verificar la diferencia de inventario de laboratorio.
6. **Administrador:** consultar catálogo, cuentas de prueba y configuración.
7. **Cliente:** consultar la carta, iniciar como cliente del laboratorio y solicitar una reserva en la base independiente.

Los pasos 1–7 requieren una validación manual real en la computadora; una compilación exitosa en CI no equivale a haberlos ejecutado.

## Control de seguridad y aislamiento
- \`GET /api/laboratorio/estado\` responde solo con perfil laboratorio configurado.
- \`POST /api/laboratorio/perfil\` exige sesión \`SOPORTE_TI\`, únicamente en laboratorio; permite roles \`ADMIN\`, \`MOZO\`, \`COCINERO\`, \`CAJA\`, \`SUPERVISOR\`, \`CLIENTE\` de **usuarios ficticios predefinidos**.
- No existe acceso de soporte a las operaciones reales mediante esos tokens: el laboratorio genera JWT con una clave distinta y usa su propio MySQL.
- Una cuenta \`CLIENTE\` no puede acceder al panel interno; la consulta protegida devuelve **403**, mientras que una consulta sin sesión devuelve **401**.
- Las acciones administrativas y los incidentes reales usan autorizaciones del servidor, no solo botones ocultos.

## Evidencias para el informe de Integrador II
- Figura: contenedores aislados y puertos 3311/3312, sin mostrar contraseñas.
- Figura: consola del laboratorio con etiqueta visible «LABORATORIO AISLADO».
- Figura: pedido, preparación, entrega y cobro de prueba, identificados como **ficticios**.
- Figura: consulta MySQL del laboratorio, nunca mezclada con ventas del restaurante.
- Figura: seguridad 200/401/403 y permisos de Soporte TI.
- Figura: resultados de GitHub Actions y pruebas de aislamiento.

## Precauciones
Nunca ejecutar \`docker rm\`, \`docker volume rm\`, \`docker system prune\`, \`DROP DATABASE\` o sobrescribir la base 3311 para preparar el laboratorio. No se necesitan respaldos del restaurante para inicializar las cuentas ficticias; la carga se hace de manera idempotente si no existen datos.

**Limitación:** una prueba de laboratorio no garantiza por sí sola el comportamiento de servicios externos, red productiva o configuración de producción. Se deben medir por separado sus condiciones de disponibilidad y carga.
