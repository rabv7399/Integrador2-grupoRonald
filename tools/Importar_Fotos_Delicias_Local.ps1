#requires -version 5.1
<#
Importa fotografias a los productos existentes, solo contra el backend LOCAL.
No altera precios, inventario, usuarios, pedidos ni servicios remotos.
No sustituye fotos existentes sin -Reemplazar.
#>
param([switch]$Reemplazar)
$ErrorActionPreference='Stop'
$api='http://127.0.0.1:8080'
$folder=Join-Path $PSScriptRoot '..\backend\src\main\resources\static\portal\images'
$folder=[IO.Path]::GetFullPath($folder)
if(!(Test-Path $folder)){throw "No existe la carpeta de fotos: $folder. Extrae primero el ZIP de fotografias."}
try { $null=Invoke-RestMethod -Uri "$api/api/productos" -TimeoutSec 8 } catch {
    throw 'El backend local no esta disponible en 127.0.0.1:8080. Inicia Spring Boot antes de importar fotos.'
}
$correo='admin@delicias.local'
$clave=Read-Host 'Contrasena de administrador local'
if([string]::IsNullOrWhiteSpace($clave)){throw 'Se necesita la clave local.'}
$body=@{correo=$correo;password=$clave}|ConvertTo-Json -Compress
try { $sesion=Invoke-RestMethod -Method Post -Uri "$api/api/auth/login" -Body $body -ContentType 'application/json' -TimeoutSec 15 }
catch { throw 'No se pudo iniciar sesion con el administrador local.' }
$clave=$null; $body=$null
if(!$sesion.token -or $sesion.rol -ne 'ADMIN'){throw 'Esta operacion requiere un ADMIN valido.'}
$productList=Invoke-RestMethod -Uri "$api/api/productos" -TimeoutSec 15
$fotos=@{
 'Lomo Saltado'='lomo.jpg'
 'Ají de Gallina'='aji.jpg'
 'Chicha Morada'='chicha.jpg'
 'Anticucho'='anticucho.jpg'
 'Rocoto Relleno'='rocoto.jpg'
 'Papa a la Huancaína'='papa.jpg'
 'Ceviche'='ceviche.jpg'
 'Juane'='juane.jpg'
}
$correctos=0; $omitidos=0; $errores=0
foreach($producto in $productList){
    if(!$fotos.ContainsKey([string]$producto.nombre)){continue}
    $nombre=$fotos[[string]$producto.nombre]
    $file=Join-Path $folder $nombre
    if(!(Test-Path $file)){Write-Warning "Sin foto: $nombre";$omitidos++;continue}
    if(!$Reemplazar -and $producto.imagenUrl){
        Write-Host "Conservando foto existente: $($producto.nombre)"
        $omitidos++;continue
    }
    $endpoint="$api/api/productos/$($producto.id)/imagen"
    & curl.exe --silent --show-error --fail --max-time 30 -X POST -H "Authorization: Bearer $($sesion.token)" -F "archivo=@$file;type=image/jpeg" "$endpoint" | Out-Null
    if($LASTEXITCODE -eq 0){Write-Host "Foto registrada: $($producto.nombre)";$correctos++}
    else{Write-Warning "No se pudo registrar: $($producto.nombre)";$errores++}
}
Write-Host "Delicias Peruanas: $correctos fotos nuevas; $omitidos omitidas; $errores errores."
if($errores -gt 0){throw 'Algunas fotos no pudieron importarse. Revisa el log del backend.'}
