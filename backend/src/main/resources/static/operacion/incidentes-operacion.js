'use strict';
/** Tablero de soporte. La autorización real se verifica en Spring Security. */
(()=>{
  const $=id=>document.getElementById(id);
  let incidentes=[],responsables=[],seleccionado=null;
  const titulos={'Abierto':'Pendiente','En Diagnóstico':'En atención','Resuelto':'Resuelto','Cerrado':'Cerrado'};
  const transiciones={
    'Abierto':['Abierto','En Diagnóstico'],
    'En Diagnóstico':['En Diagnóstico','Abierto','Resuelto'],
    'Resuelto':['Resuelto','En Diagnóstico','Cerrado'],
    'Cerrado':['Cerrado','En Diagnóstico']
  };
  const estado=v=>titulos[v]||v||'—';
  const valido=()=>typeof rol!=='undefined'&&['ADMIN','OPERADOR'].includes(rol)&&typeof token!=='undefined'&&Boolean(token);
  const fecha=v=>{
    if(!v)return '—';
    const d=new Date(v);
    return Number.isNaN(d.getTime())?String(v):d.toLocaleString('es-PE');
  };
  function aviso(msg,error=false){
    const p=$('incMensaje');if(!p)return;
    p.textContent=msg;p.style.color=error?'#a52a2a':'#176442';
  }
  async function apiIncidentes(ruta,opciones={}){
    if(!valido())throw Error('Inicia sesión con una cuenta autorizada.');
    const respuesta=await fetch(ruta,{
      ...opciones,cache:'no-store',
      headers:{Accept:'application/json',Authorization:'Bearer '+token,...(opciones.headers||{})}
    });
    let datos={};
    try{datos=await respuesta.json()}catch{}
    if(!respuesta.ok)throw Error(
      respuesta.status===401?'La sesión terminó. Vuelve a iniciar sesión.':
      respuesta.status===403?'No tienes permiso para esta operación.':
      respuesta.status===409?'El cambio de estado no está permitido. Sigue el orden de atención.':
      (datos.message||datos.mensaje||'Error HTTP '+respuesta.status)
    );
    return datos;
  }
  function td(valor){
    const cell=document.createElement('td');
    cell.textContent=String(valor??'—');return cell;
  }
  function dibujar(){
    const body=$('incFilas');
    if(!body)return;
    const filtro=$('incFiltroEstado').value,prioridad=$('incFiltroPrioridad').value;
    const visibles=incidentes.filter(t=>
      (!filtro||t.estado===filtro)&&(!prioridad||t.prioridad===prioridad));
    body.replaceChildren();
    $('incResumen').textContent=incidentes.length+' solicitudes registradas · '+visibles.length+' visibles.';
    if(!visibles.length){
      const tr=document.createElement('tr'),c=td('No hay incidentes para los filtros seleccionados.');
      c.colSpan=9;tr.appendChild(c);body.appendChild(tr);return;
    }
    for(const t of visibles){
      const tr=document.createElement('tr');
      tr.append(td(t.codigo),td(fecha(t.fechaRegistro)),td(t.titulo),
        td(t.moduloAfectado),td(t.prioridad));
      const estadoTd=td(''),pill=document.createElement('span');
      pill.className='inc-badge';pill.textContent=estado(t.estado);
      estadoTd.appendChild(pill);tr.appendChild(estadoTd);
      tr.append(td(t.usuarioReporta),td(t.asignadoA||'Sin asignar'));
      const accion=td(''),boton=document.createElement('button');
      boton.className='inc-abrir';boton.type='button';boton.textContent='Atender';
      boton.addEventListener('click',()=>abrirEditor(t.id));
      accion.appendChild(boton);tr.appendChild(accion);body.appendChild(tr);
    }
  }
  async function cargar(){
    if(!valido())return;
    const t=$('incResumen');t.textContent='Actualizando incidentes…';
    try{
      const resultados=await Promise.all([
        apiIncidentes('/api/incidentes'),apiIncidentes('/api/incidentes/responsables')
      ]);
      if(!Array.isArray(resultados[0])||!Array.isArray(resultados[1]))
        throw Error('El servidor devolvió un formato de datos inesperado.');
      incidentes=resultados[0];responsables=resultados[1];dibujar();
      if(seleccionado){
        const ticket=incidentes.find(v=>v.id===seleccionado);
        if(ticket)pintarEditor(ticket);
      }
    }catch(error){t.textContent=error.message;}
  }
  function pintarEditor(t){
    seleccionado=t.id;
    $('incEditor').hidden=false;
    $('incEditorTitulo').textContent=t.codigo+' · '+t.titulo;
    $('incDetalle').textContent='Reportado por: '+t.usuarioReporta+
      '\nÁrea: '+t.moduloAfectado+
      '\nFecha de registro: '+fecha(t.fechaRegistro)+
      '\nDescripción: '+t.descripcion;
    $('incPrioridad').value=t.prioridad;
    const selector=$('incEstado');
    [...selector.options].forEach(o=>o.disabled=!(transiciones[t.estado]||[]).includes(o.value));
    selector.value=t.estado;
    const assigned=$('incResponsable');
    assigned.replaceChildren();
    assigned.add(new Option('Sin asignar','0'));
    for(const responsable of responsables)
      assigned.add(new Option(responsable.nombreResponsable,String(responsable.id)));
    const actual=responsables.find(x=>x.nombreResponsable===t.asignadoA);
    assigned.value=actual?String(actual.id):'0';
    $('incComentario').value='';
  }
  function abrirEditor(id){
    const ticket=incidentes.find(t=>t.id===id);
    if(!ticket)return;
    pintarEditor(ticket);aviso('');
    cargarHistorial(id);
    $('incEditor').scrollIntoView({block:'start',behavior:'smooth'});
  }
  async function cargarHistorial(id){
    const list=$('incPasos');list.replaceChildren();
    try{
      const rows=await apiIncidentes('/api/incidentes/'+Number(id)+'/historial');
      if(!Array.isArray(rows)||!rows.length){
        const li=document.createElement('li');
        li.textContent='Este ticket es anterior al registro de historial y aún no tiene anotaciones documentadas.';
        list.appendChild(li);return;
      }
      for(const x of rows){
        const li=document.createElement('li');
        li.textContent=fecha(x.fechaCambio)+' · '+estado(x.estadoNuevo)+
          ' · '+x.realizadoPor+
          ' · '+x.comentario+
          (x.responsableNuevo?' · Responsable: '+x.responsableNuevo:'');
        list.appendChild(li);
      }
    }catch(error){
      const li=document.createElement('li');li.textContent=error.message;list.appendChild(li);
    }
  }
  document.addEventListener('DOMContentLoaded',()=>{
    const nav=document.querySelector('#sideNav [data-module="incidentes"]');
    if(!nav)return;
    nav.addEventListener('click',()=>{if(valido())cargar();});
    $('incActualizar').addEventListener('click',cargar);
    $('incFiltroEstado').addEventListener('change',dibujar);
    $('incFiltroPrioridad').addEventListener('change',dibujar);
    $('incCancelar').addEventListener('click',()=>{$('incEditor').hidden=true;seleccionado=null;aviso('');});
    $('incFormulario').addEventListener('submit',async e=>{
      e.preventDefault();
      if(!valido()||!seleccionado)return;
      const boton=$('incGuardar');boton.disabled=true;
      aviso('Guardando el seguimiento…');
      try{
        const comentario=$('incComentario').value.trim();
        if(comentario.length<5)throw Error('Explica el cambio con al menos 5 caracteres.');
        const payload={
          estado:$('incEstado').value,prioridad:$('incPrioridad').value,
          asignadoAId:Number($('incResponsable').value),comentario
        };
        const actualizado=await apiIncidentes('/api/incidentes/'+Number(seleccionado),{
          method:'PATCH',headers:{'Content-Type':'application/json'},
          body:JSON.stringify(payload)
        });
        aviso('Seguimiento guardado: '+actualizado.codigo+' · '+estado(actualizado.estado)+'.');
        await cargar();
        await cargarHistorial(actualizado.id);
      }catch(error){aviso(error.message,true)}
      finally{boton.disabled=false}
    });
  });
})();
