(() => {
 const base = location.origin; // Misma API que publica esta interfaz
 let token = "";
 let ticketActual = null;
 let responsables = [];
 const $ = id => document.getElementById(id);
 const mensaje = (id, valor, tipo = "") => {
  const e=$(id);e.textContent=valor;e.className="mensaje "+tipo;
 };
 const json = async r => {
  const t=await r.text();
  if(!t)return null;
  try{return JSON.parse(t)}catch{return {message:t}}
 };
 const headers = () => ({Authorization:"Bearer "+token,"Content-Type":"application/json"});
 function renderTickets(datos){
  const cuerpo=$("tickets");cuerpo.replaceChildren();
  if(!Array.isArray(datos)||!datos.length){
   const tr=document.createElement("tr"),td=document.createElement("td");
   td.colSpan=8;td.textContent="No se registran incidentes.";tr.append(td);cuerpo.append(tr);return;
  }
  datos.forEach(t=>{
   const tr=document.createElement("tr");
   const fecha=t.fechaRegistro ? new Date(t.fechaRegistro).toLocaleString("es-PE") : "—";
   [t.codigo,fecha,t.titulo,t.moduloAfectado,t.prioridad,t.estado,t.usuarioReporta].forEach(v=>{
    const td=document.createElement("td");td.textContent=v??"—";tr.append(td);
   });
   const accion=document.createElement("td");
   const boton=document.createElement("button");
   boton.type="button";boton.className="secundario";boton.textContent="Atender";
   boton.addEventListener("click",()=>seleccionar(t));
   accion.append(boton);tr.append(accion);
   cuerpo.append(tr);
  });
 }
 async function cargar(){
  mensaje("mensajeListado","Consultando tickets...");
  try {
   const r=await fetch(base+"/api/incidentes",{headers:headers()});
   const d=await json(r);
   if(!r.ok)throw new Error(d?.message||"Error HTTP "+r.status);
   renderTickets(d);mensaje("mensajeListado","Listado actualizado.","exito");
  }catch(e){mensaje("mensajeListado",e.message,"error")}
 }
 $("login").addEventListener("submit",async e=>{
  e.preventDefault();mensaje("mensajeAcceso","Autenticando...");
  try{
   const r=await fetch(base+"/api/auth/login",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({correo:$("correo").value.trim(),password:$("clave").value})});
   const d=await json(r);
   if(!r.ok||!d?.token)throw new Error(d?.message||"No fue posible iniciar sesión");
   if(!["ADMIN","OPERADOR"].includes(d.rol))throw new Error("Solo ADMIN u OPERADOR pueden gestionar incidentes.");
   token=d.token;$("sesion").textContent=(d.correo||"Operador")+" · "+d.rol;
   $("acceso").hidden=true;$("operacion").hidden=false;$("clave").value="";
   await cargar();
  }catch(err){token="";mensaje("mensajeAcceso",err.message,"error")}
 });
 $("formTicket").addEventListener("submit",async e=>{
  e.preventDefault();const boton=e.submitter;boton.disabled=true;
  mensaje("mensajeTicket","Registrando incidente...");
  const payload={titulo:$("titulo").value.trim(),moduloAfectado:$("modulo").value,
   descripcion:$("descripcion").value.trim(),prioridad:$("prioridad").value};
  try{
   const r=await fetch(base+"/api/incidentes",{method:"POST",headers:headers(),body:JSON.stringify(payload)});
   const d=await json(r);
   if(!r.ok)throw new Error(d?.message||"Error HTTP "+r.status);
   mensaje("mensajeTicket","Ticket "+d.codigo+" registrado. Estado: "+d.estado+".","exito");
   $("formTicket").reset();await cargar();
  }catch(err){mensaje("mensajeTicket",err.message,"error")}
  finally{boton.disabled=false}
 });
 $("actualizar").addEventListener("click",cargar);

 const transiciones={
  "Abierto":["En Diagnóstico"],
  "En Diagnóstico":["Resuelto"],
  "Resuelto":["Cerrado","En Diagnóstico"],
  "Cerrado":["En Diagnóstico"]
 };
 async function cargarResponsables() {
  const r=await fetch(base+"/api/incidentes/responsables",{headers:headers()});
  const d=await json(r);
  if(!r.ok)throw new Error(d?.message||"No se pudieron cargar los responsables");
  responsables=d;
  const selector=$("responsableGestion");
  selector.replaceChildren();
  const inicial=document.createElement("option");inicial.value="";inicial.textContent="Seleccionar responsable";selector.append(inicial);
  d.forEach(a=>{
   const o=document.createElement("option");o.value=a.id;
   o.textContent="Nivel "+a.nivel+" · "+a.nombre+" ("+a.especialidad+")";selector.append(o);
  });
 }
 async function mostrarHistorial(id) {
  const r=await fetch(base+"/api/incidentes/"+id+"/historial",{headers:headers()});
  const d=await json(r);
  if(!r.ok)throw new Error(d?.message||"No se pudo cargar el historial");
  const cuerpo=$("historialGestion");cuerpo.replaceChildren();
  if(!d.length){
   const tr=document.createElement("tr"),td=document.createElement("td");
   td.colSpan=6;td.textContent="Todavía no hay cambios de estado.";tr.append(td);cuerpo.append(tr);
  }
  d.forEach(h=>{
   const tr=document.createElement("tr");
   [new Date(h.fecha).toLocaleString("es-PE"),h.estadoAnterior,h.estadoNuevo,h.responsable,h.observacion,h.actualizadoPor].forEach(v=>{
    const td=document.createElement("td");td.textContent=v??"—";tr.append(td);
   });
   cuerpo.append(tr);
  });
 }
 async function seleccionar(t){
  ticketActual=t;
  $("gestionPanel").hidden=false;
  $("ticketSeleccionado").textContent=t.codigo+" · "+t.titulo+" · Estado actual: "+t.estado;
  const selector=$("nuevoEstado");selector.replaceChildren();
  const inicio=document.createElement("option");inicio.value="";inicio.textContent="Seleccionar nuevo estado";selector.append(inicio);
  (transiciones[t.estado]||[]).forEach(estado=>{
   const o=document.createElement("option");o.value=estado;o.textContent=estado;selector.append(o);
  });
  $("observacionGestion").value="";
  mensaje("mensajeGestion","");
  try{
   if(!responsables.length)await cargarResponsables();
   const r=responsables.find(x=>x.nombre===t.asignadoA);
   $("responsableGestion").value=r?String(r.id):"";
   await mostrarHistorial(t.id);
  }catch(e){mensaje("mensajeGestion",e.message,"error")}
  $("gestionPanel").scrollIntoView({behavior:"smooth",block:"start"});
 }
 $("formGestion").addEventListener("submit",async e=>{
  e.preventDefault();
  if(!ticketActual)return;
  const boton=e.submitter;boton.disabled=true;
  try{
   const payload={estado:$("nuevoEstado").value,responsableId:Number($("responsableGestion").value),observacion:$("observacionGestion").value.trim()};
   if(!payload.estado||!payload.responsableId||!payload.observacion)throw new Error("Complete los tres campos");
   const r=await fetch(base+"/api/incidentes/"+ticketActual.id+"/gestion",{
    method:"PUT",headers:headers(),body:JSON.stringify(payload)
   });
   const d=await json(r);
   if(!r.ok)throw new Error(d?.message||"Error HTTP "+r.status);
   mensaje("mensajeGestion","Cambio guardado. Nuevo estado: "+d.estado+".","exito");
   await cargar();
   ticketActual=d;
   $("ticketSeleccionado").textContent=d.codigo+" · "+d.titulo+" · Estado actual: "+d.estado;
   const selector=$("nuevoEstado");selector.replaceChildren();
   const inicio=document.createElement("option");inicio.value="";inicio.textContent="Seleccionar nuevo estado";selector.append(inicio);
   (transiciones[d.estado]||[]).forEach(estado=>{const o=document.createElement("option");o.value=estado;o.textContent=estado;selector.append(o)});
   $("observacionGestion").value="";
   await mostrarHistorial(d.id);
  }catch(err){mensaje("mensajeGestion",err.message,"error")}
  finally{boton.disabled=false}
 });

 $("salir").addEventListener("click",()=>{
  token="";ticketActual=null;responsables=[];$("gestionPanel").hidden=true;$("operacion").hidden=true;$("acceso").hidden=false;
  $("login").reset();mensaje("mensajeAcceso","Sesión cerrada.");
 });
})();