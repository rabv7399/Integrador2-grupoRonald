'use strict';
/** Mesa de atención comercial: ADMIN y SUPERVISOR, nunca SOPORTE_TI. */
(()=>{
  const $=id=>document.getElementById(id);
  const permitido=()=>typeof rol!=='undefined'&&['ADMIN','SUPERVISOR'].includes(rol)
    &&typeof token!=='undefined'&&Boolean(token);
  let reclamos=[],seleccionado=null;
  const posibles={
    'Pendiente':['Pendiente','En atención'],
    'En atención':['En atención','Resuelto'],
    'Resuelto':['Resuelto','En atención','Cerrado'],
    'Cerrado':[]
  };
  const fecha=v=>{if(!v)return '—';const d=new Date(v);return Number.isNaN(d.getTime())?v:d.toLocaleString('es-PE');};
  const td=v=>{const c=document.createElement('td');c.textContent=String(v??'—');return c;};
  const aviso=(msg,error=false)=>{const x=$('recMensaje');x.textContent=msg;x.style.color=error?'#a52a2a':'#176442';};
  async function api(path,opts={}){
    if(!permitido())throw Error('Los reclamos de clientes son exclusivos de administración y supervisión.');
    const response=await fetch(path,{...opts,cache:'no-store',headers:{
      Accept:'application/json',Authorization:'Bearer '+token,...(opts.headers||{})}});
    let data={};try{data=await response.json()}catch{}
    if(!response.ok)throw Error(response.status===403?'Este usuario no puede gestionar reclamos de clientes.':
      response.status===409?'La transición solicitada no está permitida.':
      (data.message||data.mensaje||'Error HTTP '+response.status));
    return data;
  }
  function dibujar(){
    const body=$('recFilas');body.replaceChildren();
    const filtro=$('recFiltroEstado').value;
    const data=reclamos.filter(r=>!filtro||r.estado===filtro);
    $('recResumen').textContent=reclamos.length+' reclamos registrados · '+data.length+' visibles.';
    if(!data.length){const row=document.createElement('tr'),cell=td('Sin reclamos para este filtro.');cell.colSpan=7;row.append(cell);body.append(row);return;}
    for(const r of data){
      const row=document.createElement('tr');
      row.append(td(r.codigo),td(fecha(r.fechaRegistro)),td(r.motivo),
        td(r.titulo),td(r.usuarioReporta),td(r.estado));
      const col=td(''),boton=document.createElement('button');
      boton.type='button';boton.className='inc-abrir';boton.textContent='Atender';
      boton.addEventListener('click',()=>abrir(r.id));col.append(boton);row.append(col);body.append(row);
    }
  }
  async function cargar(){
    if(!permitido())return;
    $('recResumen').textContent='Consultando reclamos del restaurante…';
    try{
      const rows=await api('/api/reclamos');
      if(!Array.isArray(rows))throw Error('Respuesta inesperada.');
      reclamos=rows;dibujar();
      if(seleccionado){
        const r=reclamos.find(x=>x.id===seleccionado);
        if(r)dibujarDetalle(r);
      }
    }catch(e){$('recResumen').textContent=e.message;}
  }
  function dibujarDetalle(r){
    seleccionado=r.id;
    $('recEditor').hidden=false;
    $('recEditorTitulo').textContent=r.codigo+' · '+r.titulo;
    $('recDetalle').textContent='Cliente: '+r.usuarioReporta+'\nMotivo: '+r.motivo+
      '\nFecha: '+fecha(r.fechaRegistro)+'\nDescripción: '+r.descripcion;
    const s=$('recEstado');
    [...s.options].forEach(o=>o.disabled=!(posibles[r.estado]||[]).includes(o.value));
    s.value=r.estado;
    $('recComentario').value='';
    $('recGuardar').disabled=r.estado==='Cerrado';
    aviso(r.estado==='Cerrado'?'Reclamo cerrado. El historial permanece disponible.':'');
  }
  function abrir(id){
    const r=reclamos.find(x=>x.id===id);if(!r)return;
    dibujarDetalle(r);cargarHistorial(r.id);
    $('recEditor').scrollIntoView({block:'start',behavior:'smooth'});
  }
  async function cargarHistorial(id){
    const list=$('recPasos');list.replaceChildren();
    try{
      const rows=await api('/api/reclamos/'+id+'/historial');
      if(!Array.isArray(rows))throw Error('El historial no está disponible.');
      if(!rows.length){const li=document.createElement('li');li.textContent='Sin anotaciones.';list.append(li);return;}
      for(const h of rows){
        const li=document.createElement('li');
        li.textContent=fecha(h.fechaCambio)+' · '+h.estadoNuevo+
          ' · '+h.comentario+' · '+h.realizadoPor;
        list.append(li);
      }
    }catch(e){const li=document.createElement('li');li.textContent=e.message;list.append(li);}
  }
  document.addEventListener('DOMContentLoaded',()=>{
    const nav=document.querySelector('#sideNav [data-module="reclamos"]');
    if(!nav)return;
    nav.addEventListener('click',()=>{if(permitido())cargar();});
    $('recActualizar').addEventListener('click',cargar);
    $('recFiltroEstado').addEventListener('change',dibujar);
    $('recCancelar').addEventListener('click',()=>{$('recEditor').hidden=true;seleccionado=null;aviso('');});
    $('recFormulario').addEventListener('submit',async e=>{
      e.preventDefault();
      if(!permitido()||!seleccionado)return;
      const b=$('recGuardar');b.disabled=true;
      try{
        const comentario=$('recComentario').value.trim();
        if(comentario.length<5)throw Error('Explica la atención con al menos cinco caracteres.');
        const cambio=await api('/api/reclamos/'+seleccionado,{method:'PATCH',
          headers:{'Content-Type':'application/json'},
          body:JSON.stringify({estado:$('recEstado').value,comentario})});
        aviso(cambio.codigo+' actualizado a '+cambio.estado+'.');
        await cargar();await cargarHistorial(cambio.id);
      }catch(error){aviso(error.message,true);}
      finally{b.disabled=false;}
    });
  });
})();
