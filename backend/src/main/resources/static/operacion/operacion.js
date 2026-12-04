'use strict';
// Solo presentación: los errores técnicos permanecen disponibles en /soa-demo/.
// No se alteran las respuestas HTTP ni las comprobaciones JWT del servidor.
document.addEventListener('DOMContentLoaded',()=>{
 const headline=document.getElementById('responseHeadline');
 const translate=(value)=>{
  const s=String(value||'');
  if(/(?:GET|POST|PUT|PATCH|DELETE)\s+\/api\/[^\s]+/i.test(s) && /operaci[oó]n completada|HTTP\s*2\d\d/i.test(s))return 'Información actualizada correctamente.';
  if(/\b(401|unauthorized|token jwt requerido)\b/i.test(s))return 'Tu sesión ha terminado. Vuelve a iniciar sesión.';
  if(/\b(403|forbidden|sin permisos)\b/i.test(s))return 'No tienes permiso para realizar esta operación.';
  if(/\b(409|conflict|superposici[oó]n)\b/i.test(s))return 'La operación no pudo completarse porque hay un conflicto. Revisa los datos e inténtalo de nuevo.';
  if(/\b(500|internal server|exception)\b/i.test(s))return 'No pudimos completar la operación. Inténtalo nuevamente.';
  if(/\b(400|bad request)\b/i.test(s))return 'Revisa los datos ingresados e inténtalo de nuevo.';
  return s.replace(/\bHTTP\s*(200|201)\b/gi,'Operación completada').replace(/\bJSON\b/gi,'información').replace(/\bREST\b/gi,'servicio');
 };
 if(headline){
   const clean=()=>{const s=headline.textContent||'';const t=translate(s);if(s!==t)headline.textContent=t;};
   const observer=new MutationObserver(clean);observer.observe(headline,{childList:true,characterData:true,subtree:true});clean();
 }
 document.querySelectorAll('[data-module="api"]').forEach(n=>{n.hidden=true;n.setAttribute('aria-hidden','true')});
});


// Acceso de diagnóstico exclusivo para Administrador con JWT.
document.addEventListener('DOMContentLoaded',()=>{
  const boton=document.getElementById('abrirHerramientasTecnicas');
  const app=document.getElementById('appView');
  if(!boton||!app)return;
  const actualizar=()=>{boton.hidden=Boolean(app.hidden)||typeof rol==='undefined'||rol!=='ADMIN'||!token;};
  new MutationObserver(actualizar).observe(app,{attributes:true,attributeFilter:['hidden']});
  actualizar();
  boton.addEventListener('click',async()=>{
    if(rol!=='ADMIN'||!token)return;
    const ventana=window.open('about:blank','_blank');
    if(!ventana){alert('Permite ventanas emergentes para abrir herramientas técnicas.');return;}
    ventana.document.write('<p style="font-family:sans-serif;padding:24px">Abriendo herramientas técnicas…</p>');
    try{
      const resp=await fetch('/tecnico/index.html',{headers:{Authorization:'Bearer '+token},cache:'no-store'});
      if(!resp.ok)throw new Error('No fue posible abrir las herramientas de diagnóstico.');
      const pagina=await resp.text();
      const url=URL.createObjectURL(new Blob([pagina],{type:'text/html'}));
      ventana.location.replace(url);
    }catch(error){ventana.close();alert(error.message);}
  });
});
