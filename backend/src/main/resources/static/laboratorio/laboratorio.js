'use strict';
(async () => {
  const estado=document.getElementById('estado');
  const seguro=['localhost','127.0.0.1'].includes(location.hostname)
    && location.port==='8081';
  if(!seguro) {
    estado.textContent='Entorno no verificado. No se abrirá el panel de prueba.';
    return;
  }
  try {
    const respuesta=await fetch('/api/laboratorio/estado',{
      cache:'no-store',credentials:'omit'
    });
    if(!respuesta.ok)throw Error('Laboratorio no disponible');
    const data=await respuesta.json();
    if(data.laboratorio!==true||data.puerto!==8081
        ||data.base!=='delicias_laboratorio')throw Error('Entorno incorrecto');
    estado.textContent='Entorno verificado. Abriendo el sistema original...';
    location.replace('/operacion/index.html?laboratorio=1');
  } catch {
    estado.textContent='No se pudo verificar el laboratorio aislado. No se cambiará de entorno.';
  }
})();
