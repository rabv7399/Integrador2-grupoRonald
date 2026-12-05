# Delicias Peruanas: laboratorio de Soporte TI (Windows PowerShell).
# No modifica, elimina ni reinicia contenedores existentes del restaurante.
$ErrorActionPreference = "Stop"
$repo = Split-Path -Parent $PSScriptRoot
$backend = Join-Path $repo "backend"
$nombre = "delicias-ti-lab-mysql"
$volumen = "delicias_ti_lab_mysql_data"
$base = "delicias_laboratorio"
$env:Path = "$env:SystemRoot\System32;$env:SystemRoot\System32\WindowsPowerShell\v1.0;$env:Path"
$dockerBin = "C:\Program Files\Docker\Docker\resources\bin"
if (Test-Path $dockerBin) { $env:Path = "$dockerBin;$env:Path" }

function Leer-Clave([string]$mensaje) {
    $ss = Read-Host $mensaje -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($ss)
    try {
        return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
    }
}
Write-Host ""
Write-Host "DELICIAS PERUANAS | LABORATORIO AISLADO" -ForegroundColor Green
Write-Host "Servidor: 127.0.0.1:8081 | MySQL: 127.0.0.1:3312/$base"
Write-Host "NO se modificara delicias-integrado-mysql ni su volumen." -ForegroundColor Yellow

if (-not (Test-Path (Join-Path $backend "mvnw.cmd"))) {
    throw "No se encontro Maven Wrapper en $backend"
}
& docker info --format "{{.ServerVersion}}" | Out-Null
if ($LASTEXITCODE -ne 0) { throw "Inicia Docker Desktop antes de ejecutar el laboratorio." }

$ocupado = Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue
if ($ocupado) { throw "El puerto 8081 esta ocupado. No se inicio otra instancia." }

$dbPassword = Leer-Clave "Clave EXCLUSIVA de MySQL del laboratorio (minimo 11 caracteres)"
$tiPassword = Leer-Clave "Clave de Soporte TI del laboratorio (minimo 11 caracteres)"
if ($dbPassword.Length -lt 11 -or $tiPassword.Length -lt 11) {
    throw "Las dos claves deben tener al menos 11 caracteres."
}
$env:DB_URL = "jdbc:mysql://127.0.0.1:3312/$base"
$env:DB_USER = "root"
$env:DB_PASSWORD = $dbPassword
$env:DELICIAS_LOCAL_PASSWORD = $dbPassword
$env:DELICIAS_TI_PASSWORD = $tiPassword
$env:SPRING_PROFILES_ACTIVE = "laboratorio"
$env:PORT = "8081"
$env:SERVER_ADDRESS = "127.0.0.1"
$env:DDL_AUTO = "update"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:8081,http://127.0.0.1:8081"
$random = [Security.Cryptography.RandomNumberGenerator]::Create()
try {
    $bytes = New-Object byte[] 64
    $random.GetBytes($bytes)
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
} finally { $random.Dispose() }

$contenedores = @(& docker container ls -a --format "{{.Names}}")
if ($contenedores -contains $nombre) {
    $montajes = @(& docker inspect --format "{{json .Mounts}}" $nombre | ConvertFrom-Json)
    if (-not ($montajes | Where-Object { $_.Name -eq $volumen -and $_.Destination -eq "/var/lib/mysql" })) {
        throw "Contenedor existente con almacenamiento inesperado. No se modificara."
    }
    $puertoAsignado = (& docker port $nombre "3306/tcp" | Out-String).Trim()
    if ($puertoAsignado -ne "127.0.0.1:3312") {
        throw "Contenedor existente con puerto inesperado: $puertoAsignado"
    }
    Write-Host "Reutilizando MySQL aislado y sus datos persistentes."
    & docker start $nombre | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "No se pudo iniciar MySQL del laboratorio." }
} else {
    Write-Host "Creando contenedor y volumen EXCLUSIVOS del laboratorio..."
    & docker volume create $volumen | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "No se pudo crear el volumen del laboratorio." }
    $env:MYSQL_ROOT_PASSWORD = $dbPassword
    try {
        & docker run -d --name $nombre --publish "127.0.0.1:3312:3306" --mount "type=volume,src=$volumen,dst=/var/lib/mysql" --env MYSQL_ROOT_PASSWORD --env "MYSQL_DATABASE=$base" "mysql:8.4" | Out-Null
        if ($LASTEXITCODE -ne 0) { throw "No se pudo crear MySQL aislado." }
    } finally {
        Remove-Item Env:MYSQL_ROOT_PASSWORD -ErrorAction SilentlyContinue
    }
}

Write-Host "Compilando el backend con las mismas funciones de Delicias Peruanas..."
Push-Location $backend
try {
    & .\mvnw.cmd -q -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw "La compilacion del backend fallo." }
    $jar = Get-ChildItem ".\target\backend-*.jar" -File |
        Where-Object { $_.Name -notlike "*.original" } |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (-not $jar) { throw "No se encontro el JAR del backend." }
    Write-Host ""
    Write-Host "Laboratorio disponible en http://localhost:8081/laboratorio/index.html" -ForegroundColor Green
    Write-Host "Deja esta ventana abierta. Ctrl+C detiene solo este backend." -ForegroundColor Yellow
    & java -jar $jar.FullName
} finally {
    Pop-Location
}
