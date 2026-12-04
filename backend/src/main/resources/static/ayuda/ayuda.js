'use strict';
(()=>{const $=id=>document.getElementById(id);let token='';
const status=(text,error=false)=>{const el=$('mensaje');el.textContent=text;el.className=error?'error':'ok';};
const request=async(url,opts={})=>{const response=await fetch(url,{...opts,headers:{Accept:'application/json',...(opts.headers||{})}});let data={};try{data=await response.json()}catch{}return {response,data};};
$('loginForm').addEventListener('submit',async e=>{e.preventDefault();status('Comprobando tus datos…');
 try{const {response,data}=await request('/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({correo:$('correo').value.trim(),password:$('clave').value})});
 if(!response.ok||!data.token)throw Error('No pudimos iniciar sesión. Comprueba tu correo y contraseña.');
 token=data.token;$('loginArea').hidden=true;$('reportArea').hidden=false;$('clave').value='';$('cuenta').textContent=data.correo||$('correo').value;status('Sesión iniciada. Ya puedes informar tu problema.');
 }catch(e){status(e.message,true)}});
$('ticketForm').addEventListener('submit',async e=>{e.preventDefault();if(!token){status('Inicia sesión para continuar.',true);return;}
 const button=$('enviar');button.disabled=true;status('Enviando tu solicitud…');
 try{const payload={titulo:$('titulo').value.trim(),moduloAfectado:$('modulo').value,descripcion:$('descripcion').value.trim(),prioridad:'P3'};
 const {response,data}=await request('/api/incidentes',{method:'POST',headers:{Authorization:'Bearer '+token,'Content-Type':'application/json'},body:JSON.stringify(payload)});
 if(!response.ok){if(response.status===401)throw Error('Tu sesión terminó. Vuelve a ingresar.');if(response.status===403)throw Error('Tu cuenta no tiene permiso para enviar solicitudes.');throw Error('No se pudo registrar tu solicitud. Comprueba los datos e inténtalo de nuevo.');}
 $('ticketForm').reset();status('Tu solicitud '+(data.codigo||'')+' fue registrada. Conserva este código para realizar el seguimiento.');
 }catch(e){status(e.message,true)}finally{button.disabled=false}});
$('salir').addEventListener('click',()=>{token='';$('reportArea').hidden=true;$('loginArea').hidden=false;$('loginForm').reset();status('Sesión cerrada.');});
})();