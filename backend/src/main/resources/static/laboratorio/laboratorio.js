'use strict';
(()=>{
  const $=id=>document.getElementById(id);
  const frame=$('labFrame');
  let tokenSoporte='',seleccion=null,perfilEnCurso=false;
  const rutas={CLIENTE:'/cliente/index.html?laboratorio=1'};
  const rutaDe=rol=>rutas[rol]||'/operacion/index.html?laboratorio=1';
  const mensaje=(text,error=false)=>{
    const node=$('labResultado');node.textContent=text;
    node.className='message '+(error?'error':'ok');
  };
  const nota=(text,error=false)=>{
    const node=$('labMensaje');node.textContent=text;
    node.className='message '+(error?'error':'ok');
  };
  async function solicitud(url,options={}){
    const res=await fetch(url,{cache:'no-store',credentials:'omit',...options,
      headers:{Accept:'application/json',...(options.headers||{})}});
    let data={};try{data=await res.json()}catch{}
    return {res,data};
  }
  async function verificarEntorno(){
    try{
      const {res,data}=await solicitud('/api/laboratorio/estado');
      if(!res.ok||!data.laboratorio||data.puerto!==8081
         ||location.hostname!=='localhost'&&location.hostname!=='127.0.0.1'
         ||location.port!=='8081')throw Error('entorno no válido');
      $('labEstado').textContent='Laboratorio independiente activo';
      return true;
    }catch{
      $('labEstado').textContent='Laboratorio no verificado';
      nota('No se verificó el laboratorio aislado. No es seguro operar desde esta pantalla.',true);
      $('labEntrar').disabled=true;
      return false;
    }
  }
  const entorno=verificarEntorno();
  $('labLogin').addEventListener('submit',async event=>{
    event.preventDefault();
    if(!await entorno)return;
    const boton=$('labEntrar');
    boton.disabled=true;nota('Validando credenciales técnicas…');
    const pass=$('labPassword').value;
    $('labPassword').value='';
    try{
      const {res,data}=await solicitud('/api/auth/login',{
        method:'POST',headers:{'Content-Type':'application/json'},
        body:JSON.stringify({correo:$('labEmail').value.trim().toLowerCase(),password:pass})
      });
      if(!res.ok||data.rol!=='SOPORTE_TI'||!data.token){
        nota('Acceso denegado. Utiliza las credenciales autorizadas de Soporte TI.',true);
        return;
      }
      tokenSoporte=data.token;
      $('labLoginArea').hidden=true;
      $('labWorkspace').hidden=false;
      mensaje('Laboratorio iniciado. Selecciona un perfil para comenzar.');
    }catch{
      nota('No se pudo conectar al servicio del laboratorio.',true);
    }finally{boton.disabled=false;}
  });

  const enviarSesion=()=>{
    if(!seleccion||frame.src==='about:blank')return;
    frame.contentWindow?.postMessage({
      tipo:'delicias.lab.sesion',token:seleccion.token,
      rol:seleccion.rol,correo:seleccion.correo
    },location.origin);
  };
  frame.addEventListener('load',enviarSesion);
  window.addEventListener('message',event=>{
    if(event.origin!==location.origin||event.source!==frame.contentWindow)return;
    if(event.data?.tipo==='delicias.lab.vista'){
      mensaje('Vista operativa de '+event.data.rol+' preparada con datos independientes del restaurante.');
    } else if(event.data?.tipo==='delicias.lab.error'){
      mensaje('No se pudo activar este perfil. Comprueba el servicio de laboratorio.',true);
    }
  });

  document.querySelectorAll('[data-perfil]').forEach(boton=>{
    boton.addEventListener('click',async()=>{
      if(perfilEnCurso||!tokenSoporte)return;
      const rol=boton.dataset.perfil;
      perfilEnCurso=true;
      document.querySelectorAll('[data-perfil]').forEach(b=>b.disabled=true);
      mensaje('Preparando la sesión de prueba: '+rol+'…');
      try{
        if(!await verificarEntorno())throw Error('No se verificó el entorno');
        const {res,data}=await solicitud('/api/laboratorio/perfil',{
          method:'POST',headers:{
            'Content-Type':'application/json',Authorization:'Bearer '+tokenSoporte
          },
          body:JSON.stringify({rol})
        });
        if(!res.ok||data.rol!==rol||!data.token){
          throw Error(res.status===401?'Tu sesión de Soporte TI venció. Inicia sesión nuevamente.':
            'No se pudo habilitar el perfil '+rol+'.');
        }
        seleccion={rol:data.rol,correo:data.correo,token:data.token};
        document.querySelectorAll('[data-perfil]').forEach(b=>{
          b.classList.toggle('active',b.dataset.perfil===rol);
        });
        $('labFrameWrap').hidden=false;
        $('labVistaTitulo').textContent='Probando perfil: '+rol;
        $('labVistaDetalle').textContent='Operaciones reales en la base de datos del laboratorio.';
        const target=rutaDe(rol);
        if(frame.getAttribute('src')!==target)frame.setAttribute('src',target);
        else enviarSesion();
      }catch(err){
        mensaje(err.message||'Error al activar el perfil',true);
      }finally{
        perfilEnCurso=false;
        document.querySelectorAll('[data-perfil]').forEach(b=>b.disabled=false);
      }
    });
  });
  $('labCerrar').addEventListener('click',()=>{
    tokenSoporte='';seleccion=null;
    frame.src='about:blank';
    $('labFrameWrap').hidden=true;
    $('labWorkspace').hidden=true;
    $('labLoginArea').hidden=false;
    document.querySelectorAll('[data-perfil]').forEach(b=>b.classList.remove('active'));
    $('labVistaTitulo').textContent='Sin perfil seleccionado';
    nota('Sesión técnica finalizada.');
  });
})();
