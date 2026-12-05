package com.deliciasperuanas.backend.controller;

import com.deliciasperuanas.backend.dto.AuthResponse;
import com.deliciasperuanas.backend.entity.Usuario;
import com.deliciasperuanas.backend.repository.UsuarioRepository;
import com.deliciasperuanas.backend.security.JwtService;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

/**
 * SOLO laboratorio en puerto 8081: delega sesiones de cuentas ficticias.
 * Nunca crea sesiones en el restaurante ni cambia perfiles en la BD.
 */
@RestController
@Profile("laboratorio")
@RequestMapping("/api/laboratorio")
public class LaboratorioController {
    private static final Map<String,String> CUENTAS=Map.of(
        "ADMIN","admin@delicias.local",
        "MOZO","mozo@delicias.local",
        "COCINERO","cocinero@delicias.local",
        "CAJA","caja@delicias.local",
        "SUPERVISOR","supervisor@delicias.local",
        "CLIENTE","cliente@delicias.local"
    );
    private final UsuarioRepository usuarios;
    private final JwtService jwt;
    private final String dbUrl;
    private final int puerto;

    public LaboratorioController(UsuarioRepository usuarios, JwtService jwt,
            @Value("${spring.datasource.url}") String dbUrl,
            @Value("${server.port}") int puerto) {
        this.usuarios=usuarios;
        this.jwt=jwt;
        this.dbUrl=dbUrl;
        this.puerto=puerto;
    }
    private void verificarAislamiento() {
        if (!"jdbc:mysql://127.0.0.1:3312/delicias_laboratorio".equals(dbUrl)
                || puerto!=8081) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Laboratorio no habilitado en esta instalacion");
        }
    }

    @GetMapping("/estado")
    public Map<String,Object> estado() {
        verificarAislamiento();
        return Map.of("laboratorio",true,"puerto",8081,
            "entorno","LABORATORIO AISLADO","base","delicias_laboratorio");
    }

    public record SolicitudPerfil(String rol) {}

    @PostMapping("/perfil")
    public AuthResponse perfil(@RequestBody SolicitudPerfil solicitud,Authentication auth) {
        verificarAislamiento();
        if (auth==null || auth.getAuthorities().stream().noneMatch(
                a -> "ROLE_SOPORTE_TI".equals(a.getAuthority()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Solo Soporte TI puede utilizar el selector de perfiles");
        }
        String correo=CUENTAS.get(solicitud==null?null:solicitud.rol());
        if (correo==null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Perfil de prueba no reconocido");
        }
        Usuario u=usuarios.findByCorreo(correo)
            .orElseThrow(()->new ResponseStatusException(
                HttpStatus.NOT_FOUND,"Cuenta de laboratorio no preparada"));
        if(!solicitud.rol().equals(u.getRol())
                || !Boolean.TRUE.equals(u.getActivo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "La cuenta de prueba no tiene el rol esperado");
        }
        return new AuthResponse(jwt.generarToken(u),"Bearer",u.getCorreo(),u.getRol());
    }
}
