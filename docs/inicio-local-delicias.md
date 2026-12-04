# Delicias Peruanas — inicio local

Este entorno es exclusivo para desarrollo local con MySQL en `127.0.0.1:3311/delicias_peruanas`. No se ejecuta contra Aiven.

El primer inicio con el perfil `local` crea **solo registros faltantes**: seis usuarios, 22 productos, tres categorías, quince mesas, inventario y catálogos de incidentes. Los registros existentes no se sustituyen y las contraseñas existentes no se restablecen.

## Arranque

1. Detén el servidor anterior con Ctrl+C (solo el proceso Spring Boot, **no** Docker).
2. Abre PowerShell en `D:\Delicias_Integrado\backend` y ejecuta:

```powershell
git pull --ff-only
$env:Path = "$env:SystemRoot\System32\WindowsPowerShell\v1.0;$env:Path"
$env:SPRING_PROFILES_ACTIVE = "local"
$env:DB_URL = "jdbc:mysql://127.0.0.1:3311/delicias_peruanas"
$env:DB_USER = "root"
$env:DB_PASSWORD = Read-Host "Contraseña de MySQL local"
$env:DELICIAS_LOCAL_PASSWORD = Read-Host "Contraseña de las cuentas nuevas"
$env:DDL_AUTO = "update"
$env:PORT = "8080"
if (-not $env:JWT_SECRET) {
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $bytes = New-Object byte[] 64
    $rng.GetBytes($bytes)
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
    $rng.Dispose()
}
.\mvnw.cmd spring-boot:run
```

La contraseña mostrada se usa exclusivamente para el desarrollo local; **no** trasladarla a producción. La clave JWT es aleatoria y no se publica. El perfil `local` rechaza una URL de conexión diferente de la base local prevista.

## Credenciales de cuentas locales

| Rol | Correo |
| --- | --- |
| Administrador | admin@delicias.local |
| Cliente | cliente@delicias.local |
| Mozo | mozo@delicias.local |
| Cocinero | cocinero@delicias.local |
| Caja | caja@delicias.local |
| Supervisor | supervisor@delicias.local |

Todas las cuentas recién creadas usan la clave de `DELICIAS_LOCAL_PASSWORD`, almacenada únicamente como hash BCrypt en MySQL.

## Comprobación de registros

```powershell
docker exec delicias-integrado-mysql mysql -uroot -p"$env:DB_PASSWORD" delicias_peruanas -e "SELECT 'usuarios' tabla,COUNT(*) total FROM usuarios UNION ALL SELECT 'productos',COUNT(*) FROM productos UNION ALL SELECT 'categorias',COUNT(*) FROM categorias UNION ALL SELECT 'mesas',COUNT(*) FROM mesas UNION ALL SELECT 'prioridad',COUNT(*) FROM prioridad;"
```

Portal: `http://localhost:8080/portal/index.html`

Panel: `http://localhost:8080/operacion/index.html`

Centro de ayuda: `http://localhost:8080/ayuda/index.html`

Las fotografías de la carta original aún deben copiarse al repositorio: los nombres y rutas de imágenes se conservaron, pero los archivos fotográficos no están publicados en la rama.
