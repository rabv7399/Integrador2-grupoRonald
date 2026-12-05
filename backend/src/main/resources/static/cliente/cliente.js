'use strict';
(()=>{
  const $=id=>document.getElementById(id);
  let token='',correoSesion='',mesas=[];
  const mensaje=(id,texto,error=false)=>{
    const node=$(id);node.textContent=texto;node.className='feedback '+(error?'error':'ok');
  };
  const hoy=new Date();
  const local=new Date(hoy.getTime()-hoy.getTimezoneOffset()*60000);
  $('fecha').min=local.toISOString().slice(0,10);
  $('fecha').value=local.toISOString().slice(0,10);
  async function api(url,opciones={}){
    const response=await fetch(url,{cache:'no-store',credentials:'omit',...opciones,
      headers:{Accept:'application/json',...(opciones.headers||{})}});
    let data={};try{data=await response.json()}catch{}
    return {response,data};
  }
  function cerrar(){
    token='';correoSesion='';mesas=[];
    $('cuentaArea').hidden=true;$('loginArea').hidden=false;
    $('clave').value='';$('reservaMensaje').textContent='';
    $('correo').focus();
  }
  $('loginCliente').addEventListener('submit',async e=>{
    e.preventDefault();
    const boton=$('botonLogin');boton.disabled=true;
    mensaje('loginMensaje','Comprobando tus datos…');
    const password=$('clave').value;
    $('clave').value='';
    try{
      const {response,data}=await api('/api/auth/login',{
        method:'POST',headers:{'Content-Type':'application/json'},
        body:JSON.stringify({correo:$('correo').value.trim().toLowerCase(),password})
      });
      if(!response.ok||!data.token){
        mensaje('loginMensaje','Correo o contraseña incorrectos. Inténtalo nuevamente.',true);
        return;
      }
      if(data.rol!=='CLIENTE'){
        mensaje('loginMensaje','Esta cuenta pertenece al personal. Ingresa desde el acceso para trabajadores.',true);
        return;
      }
      token=data.token;correoSesion=data.correo||$('correo').value;
      $('loginArea').hidden=true;$('cuentaArea').hidden=false;
      $('identidad').textContent='Sesión iniciada: '+correoSesion;
      await cargarMesas();
    }catch{
      mensaje('loginMensaje','No pudimos conectar con el sistema. Inténtalo nuevamente.',true);
    }finally{boton.disabled=false;}
  });
  async function cargarMesas(){
    const selector=$('mesa');selector.replaceChildren();
    selector.add(new Option('Consultando mesas…',''));
    try{
      const {response,data}=await api('/api/reservas/mesas',{
        headers:{Authorization:'Bearer '+token}
      });
      if(!response.ok||!Array.isArray(data))throw Error('No se pudo consultar las mesas');
      mesas=data.filter(m=>Number.isInteger(m.id)&&Number.isInteger(m.numero)&&Number.isInteger(m.capacidad))
        .sort((a,b)=>a.numero-b.numero);
      selector.replaceChildren();selector.add(new Option('Selecciona una mesa',''));
      for(const m of mesas)selector.add(new Option('Mesa '+m.numero+' · hasta '+m.capacidad+' personas',String(m.id)));
      if(!mesas.length)mensaje('reservaMensaje','Actualmente no hay mesas disponibles para solicitar reservas.',true);
    }catch{
      selector.replaceChildren();selector.add(new Option('No se pudo cargar la lista',''));
      mensaje('reservaMensaje','No fue posible consultar las mesas. Inténtalo nuevamente.',true);
    }
  }
  $('reservaForm').addEventListener('submit',async e=>{
    e.preventDefault();
    if(!token)return cerrar();
    const mesa=mesas.find(x=>String(x.id)===$('mesa').value);
    const personas=Number($('personas').value);
    if(!mesa){mensaje('reservaMensaje','Selecciona una mesa para continuar.',true);return;}
    if(!Number.isInteger(personas)||personas<1||personas>mesa.capacidad){
      mensaje('reservaMensaje','La mesa seleccionada admite hasta '+mesa.capacidad+' personas.',true);return;
    }
    if(!$('fecha').value||!$('inicio').value||!$('fin').value){
      mensaje('reservaMensaje','Completa la fecha y las horas de tu reserva.',true);return;
    }
    if($('fecha').value<$('fecha').min||$('inicio').value>=$('fin').value){
      mensaje('reservaMensaje','Verifica la fecha y el horario: la hora final debe ser posterior a la inicial.',true);return;
    }
    const boton=$('botonReserva');boton.disabled=true;
    mensaje('reservaMensaje','Registrando tu solicitud…');
    try{
      const {response}=await api('/api/reservas',{
        method:'POST',headers:{'Content-Type':'application/json',Authorization:'Bearer '+token},
        body:JSON.stringify({cliente:correoSesion,fecha:$('fecha').value,
          horaInicio:$('inicio').value,horaFin:$('fin').value,
          cantidadPersonas:personas,mesa:{id:mesa.id}})
      });
      if(response.status===201){
        mensaje('reservaMensaje','Solicitud de reserva registrada. Está pendiente de confirmación.');
      }else if(response.status===409){
        mensaje('reservaMensaje','La mesa está ocupada en ese horario. Elige otra mesa u hora.',true);
      }else if(response.status===401){
        mensaje('reservaMensaje','Tu sesión ha terminado. Inicia sesión nuevamente.',true);
        cerrar();
      }else{
        mensaje('reservaMensaje','No se pudo registrar la reserva. Comprueba los datos e inténtalo nuevamente.',true);
      }
    }catch{
      mensaje('reservaMensaje','No pudimos conectar con el sistema. Inténtalo nuevamente.',true);
    }finally{boton.disabled=false;}
  });
  $('salir').addEventListener('click',cerrar);
  // Mismo portal de Cliente, datos 100% de laboratorio, sin almacenar el JWT.
  if(new URLSearchParams(location.search).get('laboratorio')==='1'
      &&window.parent!==window){
    window.addEventListener('message',async event=>{
      if(event.source!==window.parent||event.origin!==location.origin
          ||event.data?.tipo!=='delicias.lab.sesion'
          ||event.data?.rol!=='CLIENTE')return;
      const sesion=event.data;
      try{
        const estado=await fetch('/api/laboratorio/estado',{cache:'no-store'});
        if(!estado.ok||!(await estado.json()).laboratorio)return;
        const verificar=await fetch('/api/reservas/mesas',{
          headers:{Authorization:'Bearer '+sesion.token},cache:'no-store'});
        if(!verificar.ok)return;
        token=sesion.token;correoSesion=sesion.correo;
        $('loginArea').hidden=true;$('cuentaArea').hidden=false;
        $('identidad').textContent='Cliente de prueba: '+correoSesion;
        await cargarMesas();
        window.parent.postMessage({tipo:'delicias.lab.vista',rol:'CLIENTE'},location.origin);
      }catch{window.parent.postMessage({tipo:'delicias.lab.error'},location.origin);}
    });
  }
})();
