#requires -version 5.1
# Comprobaciones de lectura. No crea pedidos, pagos ni usuarios.
$ErrorActionPreference='Stop'
$base='http://127.0.0.1:8080'
$checks=New-Object 'System.Collections.Generic.List[object]'
function Verify($label,$url,$head=$null,$min=-1){
 try{
   $data=Invoke-RestMethod -Uri ($base+$url) -Method Get -Headers $head -TimeoutSec 20
   $count=if($data -is [Array]){$data.Count}else{-1}
   $okay=($min -lt 0 -or $count -ge $min)
   $checks.Add([pscustomobject]@{Componente=$label;Estado=if($okay){'OK'}else{'INCOMPLETO'};Total=if($count -ge 0){$count}else{'-'}})
 }catch{
   $checks.Add([pscustomobject]@{Componente=$label;Estado='ERROR';Total='-'})
 }
}
Verify 'Catalogo de productos' '/api/productos' $null 22
Verify 'Categorias' '/api/categorias' $null 3
foreach($p in @('/portal/index.html','/operacion/index.html','/ayuda/index.html','/portal/images/portada.jpg','/portal/images/rocoto.jpg','/portal/images/ceviche.jpg','/portal/images/anticucho.jpg')){
 Verify $p $p
}
$pwd=Read-Host 'Contrasena de administrador local'
try{
 $login=Invoke-RestMethod -Uri ($base+'/api/auth/login') -Method Post -ContentType 'application/json' -Body (@{correo='admin@delicias.local';password=$pwd}|ConvertTo-Json -Compress)
 $pwd=$null
 if(!$login.token){throw 'No se recibio token'}
 $hdr=@{Authorization="Bearer $($login.token)"}
 Verify 'Mesas' '/api/mesas' $hdr 15
 Verify 'Inventario' '/api/v1/inventario' $hdr 22
 Verify 'Pedidos' '/api/v1/pedidos' $hdr
 Verify 'Ventas' '/api/v1/ventas/resumen' $hdr
 Verify 'Incidentes' '/api/incidentes' $hdr
}catch{
 $checks.Add([pscustomobject]@{Componente='Login de administrador';Estado='ERROR';Total='-'})
}
$checks | Format-Table -AutoSize
if($checks.Where({$_.Estado -ne 'OK'}).Count -gt 0){Write-Warning 'Hay comprobaciones pendientes. Revisa el backend y las imagenes.'}else{Write-Host 'Delicias Peruanas: comprobaciones de lectura completadas.'}
