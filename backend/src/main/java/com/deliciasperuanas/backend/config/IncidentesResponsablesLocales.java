package com.deliciasperuanas.backend.config;

import com.deliciasperuanas.backend.entity.Usuario;
import com.deliciasperuanas.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Cuentas de demostracion exclusivas del laboratorio local.
 * Todas poseen rol tecnico OPERADOR; los niveles N1/N2/N3 se asignan
 * mediante la entidad AsignadoA, no son nuevos roles de Spring Security.
 * La contrasena proviene exclusivamente de una variable local.
 */
@Configuration
@Profile("s14-gestion-local")
public class IncidentesResponsablesLocales {
 @Bean
 CommandLineRunner cuentasSoporteLocal(UsuarioRepository usuarios, PasswordEncoder encoder) {
  return args -> {
   String clave=System.getenv("S14_SUPPORT_PASSWORD");
   if(clave==null||clave.length()<10){
    throw new IllegalStateException("Configure S14_SUPPORT_PASSWORD con 10 o mas caracteres en el laboratorio local");
   }
   String[][] cuentas={
    {"soporte.n1@delicias.local","Mesa de ayuda - Nivel 1"},
    {"soporte.n2@delicias.local","Infraestructura - Nivel 2"},
    {"soporte.n3@delicias.local","Desarrollo Java - Nivel 3"}
   };
   for(String[] cuenta:cuentas){
    if(usuarios.findByCorreo(cuenta[0]).isPresent())continue;
    Usuario u=new Usuario();
    u.setNombre(cuenta[1]);
    u.setCorreo(cuenta[0]);
    u.setPassword(encoder.encode(clave));
    u.setRol("OPERADOR");
    u.setActivo(true);
    usuarios.save(u);
   }
  };
 }
}
