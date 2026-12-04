'use strict';
(()=>{
  const $=id=>document.getElementById(id);
  let token='';
  const etiquetas={'Abierto':'Pendiente','En Diagnóstico':'En atención','Resuelto':'Resuelto','Cerrado':'Cerrado'};
  const estado=v=>etiquetas[v]||v||'Pendiente';
  const status=(text,error=false)=>{const el=$('mensaje');el.textContent=text;el.className=error?'error':'ok';};
  const request=async(url,opts={})=>{
    const response=await fetch(url,{...opts,headers:{Accept:'application/json',...(opts.headers||{})},cache:'no-store'});
    let data={};try{data=await response.json()}catch{}
    return {response,data};
  };
  const headers=()=>({Authorization:'Bearer '+token});
  function celda(texto){
    const td=document.createElement('td');td.textContent=String(texto??'—');return td;
  }
  function fecha(v){
    if(!v)return '—';
    const d=new Date(v);
    return Number.isNaN(d.getTime())?v:d.toLocaleString('es-PE');
  }
  async function cargarMisTickets(){
    if(!token)return;
    const tbody=$('misTickets');
    tbody.replaceChildren();
    const pendiente=document.createElement('tr'),td=celda('Consultando solicitudes…');
    td.colSpan=5;pendiente.appendChild(td);tbody.appendChild(pendiente);
    try{
      const {response,data}=await request('/api/incidentes/mios',{headers:headers()});
      if(!response.ok)throw Error('No fue posible consultar tus solicitudes.');
      tbody.replaceChildren();
      if(!Array.isArray(data)||!data.length){
        const tr=document.createElement('tr'),c=celda('Todavía no has registrado solicitudes.');
        c.colSpan=5;tr.appendChild(c);tbody.appendChild(tr);return;
      }
      for(const t of data){
        const tr=document.createElement('tr');
        tr.appendChild(celda(t.codigo),celda(t.titulo),celda(fecha(t.fechaRegistro)));
        const st=celda(''),label=document.createElement('span');
        label.className='estado-soporte';label.textContent=estado(t.estado);st.appendChild(label);tr.appendChild(st);
        const action=celda(''),boton=document.createElement('button');
        boton.className='btn-detalle';boton.type='button';boton.textContent='Seguimiento';
        boton.addEventListener('click',()=>verHistorial(t.id,t.codigo));
        action.appendChild(boton);tr.appendChild(action);tbody.appendChild(tr);
      }
    }catch(error){
      tbody.replaceChildren();const tr=document.createElement('tr'),c=celda(error.message);
      c.colSpan=5;tr.appendChild(c);tbody.appendChild(tr);
    }
  }
  async function verHistorial(id,codigo){
    const panel=$('detalleSeguimiento'),lista=$('pasosSeguimiento');
    panel.hidden=false;lista.replaceChildren();
    try{
      const {response,data}=await request('/api/incidentes/'+Number(id)+'/historial',{headers:headers()});
      if(!response.ok)throw Error('No fue posible cargar el seguimiento.');
      const encabezado=panel.querySelector('h3');encabezado.textContent='Seguimiento de '+codigo;
      if(!Array.isArray(data)||!data.length){
        const li=document.createElement('li');li.textContent='La solicitud está registrada; no hay actualizaciones documentadas.';lista.appendChild(li);return;
      }
      for(const h of data){
        const li=document.createElement('li');
        li.textContent=fecha(h.fechaCambio)+' · '+estado(h.estadoNuevo)+' · '+h.comentario;
        lista.appendChild(li);
      }
    }catch(error){const li=document.createElement('li');li.textContent=error.message;lista.appendChild(li);}
  }
  $('loginForm').addEventListener('submit',async e=>{
    e.preventDefault();status('Comprobando tus datos…');
    try{
      const {response,data}=await request('/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},
        body:JSON.stringify({correo:$('correo').value.trim(),password:$('clave').value})});
      if(!response.ok||!data.token)throw Error('No pudimos iniciar sesión. Comprueba tu correo y contraseña.');
      token=data.token;$('loginArea').hidden=true;$('reportArea').hidden=false;
      $('clave').value='';$('cuenta').textContent=data.correo||$('correo').value;
      status('Sesión iniciada. Ya puedes informar tu problema.');
      await cargarMisTickets();
    }catch(e){status(e.message,true)}
  });
  $('ticketForm').addEventListener('submit',async e=>{
    e.preventDefault();if(!token){status('Inicia sesión para continuar.',true);return;}
    const button=$('enviar');button.disabled=true;status('Enviando tu solicitud…');
    try{
      const payload={titulo:$('titulo').value.trim(),moduloAfectado:$('modulo').value,
        descripcion:$('descripcion').value.trim(),prioridad:'P3'};
      const {response,data}=await request('/api/incidentes',{method:'POST',
        headers:{...headers(),'Content-Type':'application/json'},body:JSON.stringify(payload)});
      if(!response.ok)throw Error(response.status===401?'Tu sesión terminó. Vuelve a ingresar.':
        response.status===403?'Tu cuenta no tiene permiso para enviar solicitudes.':
        'No se pudo registrar tu solicitud. Comprueba los datos e inténtalo de nuevo.');
      $('ticketForm').reset();status('Tu solicitud '+(data.codigo||'')+' fue registrada. Conserva este código para realizar el seguimiento.');
      await cargarMisTickets();
    }catch(e){status(e.message,true)}finally{button.disabled=false}
  });
  $('refrescarMisTickets').addEventListener('click',cargarMisTickets);
  $('salir').addEventListener('click',()=>{
    token='';$('reportArea').hidden=true;$('loginArea').hidden=false;
    $('loginForm').reset();$('detalleSeguimiento').hidden=true;
    $('misTickets').replaceChildren();status('Sesión cerrada.');
  });
})();
