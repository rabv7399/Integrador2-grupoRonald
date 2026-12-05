'use strict';
/* Comprobación visual de permisos, exclusivamente con respuestas HTTP reales.
 * No persiste ni imprime contraseñas, JWT, cabeceras Authorization ni contenido
 * privado de la API. El JWT del cliente se usa solo en esta prueba, en memoria.
 */
(()=>{
  const el=id=>document.getElementById(id);
  const ruta='/api/panel-interno/acceso';
  const casos=[
    {id:'200',esperado:200,perfil:'SOPORTE_TI',descripcion:'Acceso al panel autorizado'},
    {id:'401',esperado:401,perfil:'Sin autenticación',descripcion:'Solicitud sin JWT'},
    {id:'403',esperado:403,perfil:'CLIENTE',descripcion:'Entrada al panel interno denegada'}
  ];
  const resultados={};
  const esAdmin=()=>typeof rol!=='undefined' && rol==='SOPORTE_TI'
    && typeof token!=='undefined' && Boolean(token);
  const ahora=()=>new Date().toLocaleString('es-PE');
  let ocupado=false;

  function actualizarResumen(){
    const comprobados=casos.filter(c=>resultados[c.id]?.correcto).length;
    const ejecutados=casos.filter(c=>Object.hasOwn(resultados,c.id)).length;
    const resumen=el('segResumen');
    if(resumen)resumen.textContent=ejecutados===0
      ?'Sin pruebas ejecutadas. Los resultados aparecerán al consultar el servidor.'
      :comprobados+' de 3 controles verificados con respuesta real del servidor'
        +(ejecutados>comprobados?' · hay resultados por revisar':'');
    const copiar=el('segCopiar');
    if(copiar)copiar.disabled=ejecutados===0;
  }
  function registrar(id,estado,ms,detalle){
    if(!esAdmin())return;
    const c=casos.find(x=>x.id===id);
    if(!c)return;
    const correcto=estado===c.esperado;
    const registro={estado,ms,detalle,correcto,fecha:ahora()};
    resultados[id]=registro;
    const tarjeta=el('segPrueba'+id);
    if(tarjeta)tarjeta.dataset.resultado=correcto?'correcto':'fallido';
    const status=el('segEstado'+id);
    if(status)status.textContent=typeof estado==='number'
      ?'HTTP '+estado+' · '+(correcto?'Verificado':'No coincide')
      :'Sin respuesta HTTP';
    const tiempo=el('segTiempo'+id);
    if(tiempo)tiempo.textContent=ms===null?'—':ms+' ms';
    const texto=el('segDetalle'+id);
    if(texto)texto.textContent=detalle;
    const fecha=el('segFecha'+id);
    if(fecha)fecha.textContent=registro.fecha;
    actualizarResumen();
  }
  function bloquear(valor){
    ocupado=valor;
    for(const id of ['segProbarAdmin','segProbarCliente']){
      const btn=el(id);
      if(btn)btn.disabled=valor;
    }
  }
  async function consultar(jwt,usarAutorizacion){
    const cabeceras={Accept:'application/json'};
    if(usarAutorizacion)cabeceras.Authorization='Bearer '+jwt;
    const inicio=performance.now();
    try{
      const respuesta=await fetch(ruta,{
        method:'GET',headers:cabeceras,cache:'no-store',credentials:'omit'
      });
      return {estado:respuesta.status,ms:Math.round(performance.now()-inicio)};
    }catch{
      return {estado:null,ms:null};
    }
  }
  document.addEventListener('DOMContentLoaded',()=>{
    const admin=el('segProbarAdmin'),cliente=el('segProbarCliente');
    if(!admin||!cliente)return;
    actualizarResumen();

    admin.addEventListener('click',async()=>{
      if(ocupado||!esAdmin())return;
      const sesionAdmin=token;
      bloquear(true);
      el('segAviso').textContent='Comprobando acceso autorizado y solicitud sin JWT…';
      try{
        const autorizado=await consultar(sesionAdmin,true);
        if(!esAdmin()||token!==sesionAdmin)return;
        registrar('200',autorizado.estado,autorizado.ms,autorizado.estado===200
          ?'El servidor autorizó el panel interno a Soporte TI.'
          :'No se obtuvo HTTP 200; comprobar sesión y servicio.');
        const anonimo=await consultar('',false);
        if(!esAdmin()||token!==sesionAdmin)return;
        registrar('401',anonimo.estado,anonimo.ms,anonimo.estado===401
          ?'El servidor exigió una sesión para entrar al panel interno.'
          :'El servidor no respondió con HTTP 401 como se esperaba.');
        el('segAviso').textContent='Comprobaciones finalizadas. Los resultados se basan en respuestas HTTP.';
      }finally{bloquear(false);}
    });

    cliente.addEventListener('click',async()=>{
      if(ocupado||!esAdmin())return;
      const correo=el('segCorreoCliente').value.trim();
      const campo=el('segClaveCliente');
      const clave=campo.value;
      campo.value='';
      const sesionAdmin=token;
      if(!correo||!clave){
        el('segAviso').textContent='Introduce el correo y la contraseña de una cuenta CLIENTE de prueba.';
        return;
      }
      bloquear(true);
      el('segAviso').textContent='Autenticando temporalmente la cuenta CLIENTE…';
      try{
        let credencial;
        try{
          const respuesta=await fetch('/api/auth/login',{
            method:'POST',
            headers:{'Content-Type':'application/json',Accept:'application/json'},
            body:JSON.stringify({correo,password:clave}),
            cache:'no-store',credentials:'omit'
          });
          if(!respuesta.ok){
            el('segAviso').textContent='No se pudo autenticar la cuenta de prueba (HTTP '+respuesta.status+'). Verifica los datos.';
            return;
          }
          credencial=await respuesta.json();
        }catch{
          el('segAviso').textContent='Error de conexión al autenticar la cuenta de prueba.';
          return;
        }
        if(!esAdmin()||token!==sesionAdmin)return;
        if(credencial?.rol!=='CLIENTE'||typeof credencial?.token!=='string'||!credencial.token){
          el('segAviso').textContent='La cuenta autenticada no tiene rol CLIENTE. No se realizó la prueba.';
          return;
        }
        const resultado=await consultar(credencial.token,true);
        credencial=null;
        if(!esAdmin()||token!==sesionAdmin)return;
        registrar('403',resultado.estado,resultado.ms,resultado.estado===403
          ?'Spring Security denegó el acceso del Cliente al panel de operaciones.'
          :'El servidor no devolvió HTTP 403; revisar las reglas de autorización.');
        el('segAviso').textContent='Prueba de permisos finalizada. La sesión de soporte TI no se modificó.';
      }finally{bloquear(false);}
    });

    el('segCopiar').addEventListener('click',async()=>{
      if(!esAdmin())return;
      const filas=[
        'DELICIAS PERUANAS · VERIFICACIÓN DE CONTROL DE ACCESO',
        'Fecha de registro: '+ahora(),
        'Recurso evaluado: GET '+location.origin+ruta,
        'Fuente: solicitudes HTTP reales desde Herramientas técnicas',
        ...casos.map(c=>{
          const x=resultados[c.id];
          return c.perfil+' · esperado HTTP '+c.esperado+' · '+(
            x?'obtenido '+(x.estado===null?'sin respuesta':'HTTP '+x.estado)
              +' · '+(x.ms===null?'sin medición':x.ms+' ms')
              +' · '+(x.correcto?'CONFORME':'NO CONFORME')
              +' · '+x.fecha:'PENDIENTE'
          );
        }),
        'Nota: no se incluyen contraseñas, tokens ni datos privados.'
      ];
      const texto=filas.join('\n');
      try{
        await navigator.clipboard.writeText(texto);
        el('segAviso').textContent='Resumen copiado. Puedes pegarlo en el informe técnico.';
      }catch{
        el('segAviso').textContent='El navegador no permitió copiar. Selecciona los resultados visuales para documentarlos.';
      }
    });
  });
})();