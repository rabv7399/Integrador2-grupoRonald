'use strict';
(()=>{
  const $=id=>document.getElementById(id);
  let token='',rol='',tipoSolicitud='';
  const estados={'Abierto':'Pendiente','En Diagnóstico':'En atención','Pendiente':'Pendiente','En atención':'En atención','Resuelto':'Resuelto','Cerrado':'Cerrado'};
  const estado=v=>estados[v]||v||'Pendiente';
  const empleados=new Set(['ADMIN','OPERADOR','MOZO','COCINERO','CAJA','SUPERVISOR','SOPORTE_TI']);
  const status=(mensaje,error=false)=>{const p=$('mensaje');p.textContent=mensaje;p.className=error?'error':'ok'};
  const request=async(url,opciones={})=>{
    const respuesta=await fetch(url,{...opciones,cache:'no-store',
      headers:{Accept:'application/json',...(opciones.headers||{})}});
    let datos={};try{datos=await respuesta.json()}catch{}
    return {respuesta,datos};
  };
  const headers=()=>({Authorization:'Bearer '+token});
  const ruta=()=>tipoSolicitud==='RECLAMO'?'/api/reclamos':'/api/incidentes';
  const crearCelda=(valor)=>{const el=document.createElement('td');el.textContent=String(valor??'—');return el};
  const fecha=v=>{if(!v)return '—';let d=new Date(v);return Number.isNaN(d.getTime())?String(v):d.toLocaleString('es-PE');};
  function configurarFormulario(){
    const cliente=tipoSolicitud==='RECLAMO';
    $('cabeceraAyuda').textContent=cliente?'Atención al cliente':'Soporte del sistema';
    $('tipoAyuda').textContent=cliente?'RECLAMOS Y ATENCIÓN AL CLIENTE':'INCIDENTES TÉCNICOS DEL PERSONAL';
    $('tituloAyuda').textContent=cliente?'Tu opinión es importante.':'Reporta un problema del sistema.';
    $('descripcionAyuda').textContent=cliente
      ?'Tu reclamo será atendido exclusivamente por el administrador o supervisor del restaurante.'
      :'Si un módulo del sistema presenta un error durante tu trabajo, nuestro equipo de Soporte TI hará seguimiento.';
    $('notaAyuda').textContent=cliente
      ?'Este canal no es para fallos técnicos del software. No compartas información bancaria.'
      :'Este canal atiende fallos del software. Para reclamos de clientes se utiliza la atención del restaurante.';
    $('reportTitle').textContent=cliente?'Presentar un reclamo':'Informar una falla técnica';
    $('reportHint').textContent=cliente
      ?'Se enviará al restaurante, no al desarrollador del software.'
      :'Se enviará a Soporte TI. Describe qué falló y en qué operación.';
    $('misSolicitudesTitulo').textContent=cliente?'Mis reclamos':'Mis incidentes técnicos';
    $('notaSeguimiento').textContent=cliente
      ?'El restaurante responderá y actualizará el estado de tu reclamo.'
      :'Revisa el diagnóstico y seguimiento que registre Soporte TI.';
    $('etiquetaModulo').textContent=cliente?'Motivo del reclamo':'Módulo afectado';
    const opciones=cliente
      ?[['ATENCION','Atención en el restaurante'],['PEDIDO','Pedido'],['ENTREGA','Entrega'],['RESERVA','Reserva'],['COBRO','Cobro'],['OTRO','Otro reclamo']]
      :[['Pedidos','Pedidos'],['Reservas','Reservas'],['Inventario','Inventario'],['Caja','Caja'],['Acceso','Ingreso al sistema'],['Otro','Otro módulo']];
    const selector=$('modulo');selector.replaceChildren();selector.add(new Option('Selecciona una opción',''));
    for(const [value,label] of opciones)selector.add(new Option(label,value));
    $('detalleSeguimiento').hidden=true;
    $('ticketForm').reset();
  }
  async function cargarMisTickets(){
    if(!token||!tipoSolicitud)return;
    const body=$('misTickets');body.replaceChildren();
    const espera=document.createElement('tr'),td=crearCelda('Consultando solicitudes…');td.colSpan=5;espera.append(td);body.append(espera);
    try{
      const {respuesta,datos}=await request(ruta()+'/mios',{headers:headers()});
      if(!respuesta.ok||!Array.isArray(datos))throw Error('No se pudieron consultar tus solicitudes.');
      body.replaceChildren();
      if(!datos.length){
        const fila=document.createElement('tr'),c=crearCelda('Todavía no has enviado solicitudes.');
        c.colSpan=5;fila.append(c);body.append(fila);return;
      }
      for(const item of datos){
        const fila=document.createElement('tr');
        fila.append(crearCelda(item.codigo),crearCelda(item.titulo),crearCelda(fecha(item.fechaRegistro)));
        const columna=crearCelda(''),etiqueta=document.createElement('span');
        etiqueta.className='estado-soporte';etiqueta.textContent=estado(item.estado);
        columna.append(etiqueta);fila.append(columna);
        const accion=crearCelda(''),boton=document.createElement('button');boton.type='button';
        boton.className='btn-detalle';boton.textContent='Seguimiento';
        boton.addEventListener('click',()=>verHistorial(item.id,item.codigo));
        accion.append(boton);fila.append(accion);body.append(fila);
      }
    }catch(error){
      body.replaceChildren();const fila=document.createElement('tr'),c=crearCelda(error.message);
      c.colSpan=5;fila.append(c);body.append(fila);
    }
  }
  async function verHistorial(id,codigo){
    const panel=$('detalleSeguimiento'),lista=$('pasosSeguimiento');
    panel.hidden=false;lista.replaceChildren();panel.querySelector('h3').textContent='Seguimiento de '+codigo;
    try{
      const {respuesta,datos}=await request(ruta()+'/'+Number(id)+'/historial',{headers:headers()});
      if(!respuesta.ok||!Array.isArray(datos))throw Error('No se pudo consultar el historial.');
      if(!datos.length){const li=document.createElement('li');li.textContent='Todavía no hay anotaciones de seguimiento.';lista.append(li);return;}
      for(const paso of datos){
        const li=document.createElement('li');
        li.textContent=fecha(paso.fechaCambio)+' · '+estado(paso.estadoNuevo)+' · '+paso.comentario;
        lista.append(li);
      }
    }catch(error){const li=document.createElement('li');li.textContent=error.message;lista.append(li);}
  }
  $('loginForm').addEventListener('submit',async e=>{
    e.preventDefault();status('Comprobando credenciales…');
    try{
      const {respuesta,datos}=await request('/api/auth/login',{method:'POST',
        headers:{'Content-Type':'application/json'},
        body:JSON.stringify({correo:$('correo').value.trim(),password:$('clave').value})});
      if(!respuesta.ok||!datos.token)throw Error('No fue posible iniciar sesión. Revisa tus credenciales.');
      if(datos.rol!=='CLIENTE'&&!empleados.has(datos.rol))throw Error('Tu perfil no dispone de este centro de atención.');
      token=datos.token;rol=datos.rol;tipoSolicitud=rol==='CLIENTE'?'RECLAMO':'INCIDENTE';
      $('loginArea').hidden=true;$('reportArea').hidden=false;
      $('clave').value='';$('cuenta').textContent=datos.correo||$('correo').value;
      configurarFormulario();
      status(rol==='CLIENTE'?'Tu reclamo será recibido por el restaurante.':'Tus incidentes serán recibidos por Soporte TI.');
      await cargarMisTickets();
    }catch(error){status(error.message,true);}
  });
  $('ticketForm').addEventListener('submit',async e=>{
    e.preventDefault();
    if(!token||!tipoSolicitud){status('Inicia sesión.',true);return;}
    const boton=$('enviar');boton.disabled=true;status('Registrando solicitud…');
    try{
      const payload=tipoSolicitud==='RECLAMO'
        ?{titulo:$('titulo').value.trim(),motivo:$('modulo').value,descripcion:$('descripcion').value.trim()}
        :{titulo:$('titulo').value.trim(),moduloAfectado:$('modulo').value,descripcion:$('descripcion').value.trim(),prioridad:'P3'};
      const {respuesta,datos}=await request(ruta(),{method:'POST',
        headers:{...headers(),'Content-Type':'application/json'},body:JSON.stringify(payload)});
      if(!respuesta.ok)throw Error(respuesta.status===403?'Tu perfil no tiene permiso para este tipo de solicitud.':
        respuesta.status===401?'La sesión caducó. Inicia sesión de nuevo.':
        'No se pudo registrar la solicitud. Revisa los datos.');
      $('ticketForm').reset();
      status('Solicitud '+(datos.codigo||'')+' registrada en '+(tipoSolicitud==='RECLAMO'?'Atención del restaurante.':'Soporte TI.'));
      await cargarMisTickets();
    }catch(error){status(error.message,true);}finally{boton.disabled=false;}
  });
  $('refrescarMisTickets').addEventListener('click',cargarMisTickets);
  $('salir').addEventListener('click',()=>{
    token='';rol='';tipoSolicitud='';
    $('reportArea').hidden=true;$('loginArea').hidden=false;
    $('loginForm').reset();$('detalleSeguimiento').hidden=true;$('misTickets').replaceChildren();
    $('cabeceraAyuda').textContent='Centro de atención';
    $('tituloAyuda').textContent='Cuéntanos qué ocurrió.';
    status('Sesión cerrada.');
  });
})();
