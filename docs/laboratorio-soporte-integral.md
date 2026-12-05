# Laboratorio de Soporte TI · acceso integral

## Objetivo

El personal técnico inicia sesión con una **única cuenta SOPORTE_TI** y utiliza
el mismo panel de gestión del restaurante, sin selector ni suplantación visual
de roles. El técnico puede recorrer los procesos de administración, mozo,
cocina, caja, inventario, reservas y seguimiento de incidentes.

Las pruebas generan datos reales **solo dentro de la base de laboratorio**,
nunca dentro de la operación del restaurante.

## Dirección y credenciales

- Arranque: `tools/Iniciar_Laboratorio_TI.ps1`, desde la raíz del repositorio.
- Acceso: `http://localhost:8081/laboratorio/index.html`.
- El enlace verifica el entorno y abre `/operacion/index.html?laboratorio=1`.
- Usuario: `soporte@delicias.local`.
- Contraseña: la configurada en `DELICIAS_TI_PASSWORD` al arrancar; no se fija
  ninguna contraseña de Soporte TI en el repositorio.
- El JWT permanece únicamente en la memoria del navegador.

## Separación física y de permisos

| Parámetro | Operación local | Laboratorio |
| --- | --- | --- |
| Servidor | `127.0.0.1:8080` | `127.0.0.1:8081` |
| MySQL | `127.0.0.1:3311` | `127.0.0.1:3312` |
| Base | `delicias_peruanas` | `delicias_laboratorio` |
| Perfil Spring | `local` | `laboratorio` |
| Acceso Soporte TI | Solo herramientas técnicas | Todos los módulos operativos |

La validación de entorno en `LaboratorioEnvironmentGuard` detiene el inicio
si el laboratorio apunta a otro servidor, puerto o perfil.
`LaboratorioAcceso` comprueba adicionalmente la cuenta técnica,
el perfil de Spring, la URL de MySQL, la IP del servidor y el puerto
antes de conceder funciones operativas a Soporte TI.

El JWT se autentica contra el usuario almacenado en el servidor. El rol
SOPORTE_TI adquiere permisos adicionales solo durante sesiones del
laboratorio correctamente configurado. En los perfiles normales no se
añaden esos permisos. El frontend comprueba `/api/laboratorio/estado`
antes de habilitar la vista integral.

## Prueba funcional de extremo a extremo

1. Inicia el laboratorio sin detener el MySQL ni el backend del restaurante.
2. Accede con Soporte TI. Deben mostrarse todos los módulos en el mismo panel.
3. En **Pedidos**, registra un pedido ficticio de mesa; confírmalo.
4. En **Cocina**, marca sus platos como LISTOS.
5. En **Pedidos**, marca los platos como ENTREGADOS.
6. En **Caja**, realiza el cobro con el método disponible.
7. Verifica que la venta figure en **Ventas del día**, y que se haya
   actualizado el inventario de la base del laboratorio.
8. Revisa que la misma operación y los mismos identificadores **no**
   aparezcan en el restaurante local.
9. Verifica que los pedidos e inventario reales no hayan sido modificados.
10. En el puerto 8080, comprueba que Soporte TI conserva acceso técnico,
    pero no permisos operativos adicionales. El cliente sin perfil de
    personal debe seguir recibiendo 403 para el panel.

## Condiciones de aceptación

- No existe selector de roles en la pantalla de acceso al laboratorio.
- Soporte TI completa el ciclo pedido → cocina → entrega → cobro con un
  único JWT y sin cambiar de sesión.
- Una solicitud con rol CLIENTE no tiene permisos para operaciones internas.
- Una solicitud no autenticada recibe HTTP 401 en recursos protegidos.
- Toda escritura de prueba queda limitada a `delicias_laboratorio`.
- La elevación de permisos no funciona en `local` ni en producción.

**La implementación en código no sustituye a la prueba local.**
Hay que ejecutar esta secuencia y registrar los resultados antes de dar
por aprobada la separación en la instalación concreta.
