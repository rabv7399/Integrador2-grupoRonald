'use strict';
/* Consola técnica de Delicias Peruanas.
 * Exclusiva de SOPORTE_TI en la interfaz. Los permisos reales se verifican en Spring Security.
 * Las solicitudes salen al MISMO servidor del restaurante; no se usan URL externas.
 * Los JWT se mantienen solo en la memoria de la sesión y nunca se imprimen.
 */
(()=>{
  const rutasPermitidas=new Set([
    '/api/productos','/api/categorias','/api/mesas','/api/v1/pedidos',
    '/api/v1/inventario','/api/v1/ventas/resumen','/api/incidentes',
    '/api/reclamos' // Permiso denegado esperado para SOPORTE_TI (solo lectura).
  ]);
  const historico=[];
  const el=id=>document.getElementById(id);
  const esAdmin=()=>typeof rol!=='undefined'&&rol==='SOPORTE_TI'&&typeof token!=='undefined'&&Boolean(token);
  const ocultarClave=key=>/passw(or)?d|contrasen|secret|token|authoriz|cookie|api.?key|firmaSolicitud|clave|hash|credential/i.test(key);

  function limpiarDatos(value, profundidad=0){
    if(profundidad>8)return '[profundidad limitada]';
    if(Array.isArray(value))return value.slice(0,50).map(v=>limpiarDatos(v,profundidad+1));
    if(value&&typeof value==='object'){
      const result={};
      for(const [key,v] of Object.entries(value).slice(0,80)){
        result[key]=ocultarClave(key)?'[OCULTO]':limpiarDatos(v,profundidad+1);
      }
      return result;
    }
    if(typeof value==='string'&&value.length>3000)return value.slice(0,3000)+'…';
    return value;
  }
  const formato=obj=>{
    const json=JSON.stringify(limpiarDatos(obj),null,2);
    return json.length>12500?json.slice(0,12500)+'\n... salida limitada para seguridad y lectura':json;
  };
  function registrar(item){
    if(!esAdmin())return;
    historico.unshift(item);
    historico.splice(20);
    const list=el('diagHistorial');
    if(!list)return;
    list.replaceChildren();
    for(const x of historico){
      const li=document.createElement('li');
      li.textContent=x.hora+' · '+x.metodo+' '+x.ruta+' · HTTP '+x.estado+' · '+x.ms+' ms';
      list.appendChild(li);
    }
  }
  // Instrumenta las llamadas de la interfaz sin modificar su resultado ni registrar cuerpos
  // enviados por usuarios, contraseñas o tokens.
  if(typeof api==='function'){
    const original=api;
    api=async function(url,method='GET',body=null,headers={}){
      const inicio=performance.now();
      const respuesta=await original(url,method,body,headers);
      if(esAdmin()&&typeof url==='string'&&url.startsWith('/api/')
          &&!url.startsWith('/api/auth/')){
        registrar({hora:new Date().toLocaleTimeString('es-PE'),metodo:method,
          ruta:url.split('?')[0],estado:respuesta.status,
          ms:Math.round(performance.now()-inicio)});
      }
      return respuesta;
    };
  }
  document.addEventListener('DOMContentLoaded',()=>{
    const boton=el('abrirHerramientasTecnicas');
    const panel=el('appView');
    const consola=el('module-diagnostico');
    const formulario=el('diagForm');
    if(!boton||!panel||!consola||!formulario)return;
    const actualizar=()=>{boton.hidden=panel.hidden||!esAdmin();};
    new MutationObserver(actualizar).observe(panel,{attributes:true,attributeFilter:['hidden']});
    actualizar();

    function abrir(){
      if(!esAdmin())return;
      document.querySelectorAll('.view-module').forEach(item=>{item.hidden=true;});
      consola.hidden=false;
      document.querySelectorAll('#sideNav [data-module]').forEach(btn=>{
        btn.classList.remove('active');btn.removeAttribute('aria-current');
      });
      const titulo=el('workspaceTitle');
      if(titulo)titulo.textContent='Diagnóstico técnico';
      const seguridad=location.protocol==='https:'
        ?'HTTPS activo · conexión cifrada con TLS'
        :location.hostname==='localhost'||location.hostname==='127.0.0.1'
          ?'HTTP local · sin TLS; usar HTTPS al publicar el sistema'
          :'HTTP sin cifrado · comprobar configuración HTTPS antes de usar en red';
      el('diagTransporte').textContent=location.origin+' · '+seguridad;
      el('diagUrl').textContent=location.origin;
      actualizar();
      consola.scrollIntoView({block:'start'});
    }
    boton.addEventListener('click',abrir);
    el('diagVolver').addEventListener('click',()=>{
      if(esAdmin()&&typeof abrirModulo==='function')abrirModulo('inicio');
    });
    formulario.addEventListener('submit',async event=>{
      event.preventDefault();
      if(!esAdmin())return;
      const ruta=el('diagEndpoint').value;
      if(!rutasPermitidas.has(ruta))return;
      const sinToken=el('diagSinToken').checked;
      const botonConsulta=el('diagConsultar');
      const direccion=new URL(ruta,location.origin);
      botonConsulta.disabled=true;
      el('diagUrl').textContent='GET '+direccion.href;
      el('diagEstado').textContent='Consultando…';
      el('diagHeaders').textContent='—';
      el('diagJson').textContent='Consultando servidor…';
      const inicio=performance.now();
      try{
        const response=await fetch(direccion.href,{
          method:'GET',cache:'no-store',
          headers:sinToken?{Accept:'application/json'}:
            {Accept:'application/json',Authorization:'Bearer '+token}
        });
        const ms=Math.round(performance.now()-inicio);
        const raw=await response.text();
        let datos;
        try{datos=raw?JSON.parse(raw):{mensaje:'Respuesta sin cuerpo'};}
        catch{datos={contenido:raw.slice(0,4000)};}
        el('diagEstado').textContent='HTTP '+response.status+' '+response.statusText;
        el('diagEstado').dataset.ok=response.ok?'si':'no';
        el('diagTiempo').textContent=ms+' ms';
        const cabeceras={
          'content-type':response.headers.get('content-type')||'no indicado',
          'cache-control':response.headers.get('cache-control')||'no indicado',
          'x-request-id':response.headers.get('x-request-id')||'no indicado'
        };
        el('diagHeaders').textContent=formato(cabeceras);
        el('diagJson').textContent=formato(datos);
        el('diagNota').textContent=sinToken
          ?'Solicitud intencional sin JWT: los recursos protegidos deben devolver HTTP 401. La consulta no modifica datos.'
          :'Resultado real del backend. Las operaciones siguen protegidas por JWT y permisos del servidor.';
        registrar({hora:new Date().toLocaleTimeString('es-PE'),metodo:'GET',
          ruta:ruta+(sinToken?' [sin JWT]':''),estado:response.status,ms});
      }catch(error){
        el('diagEstado').textContent='Error de conexión';
        el('diagTiempo').textContent=Math.round(performance.now()-inicio)+' ms';
        el('diagJson').textContent=String(error.message||error);
        el('diagNota').textContent='No se recibió respuesta HTTP; comprobar si el servidor está iniciado.';
      }finally{botonConsulta.disabled=false;}
    });
  });
})();
