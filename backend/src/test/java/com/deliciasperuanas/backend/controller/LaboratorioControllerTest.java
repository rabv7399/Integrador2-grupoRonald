package com.deliciasperuanas.backend.controller;

import com.deliciasperuanas.backend.entity.Usuario;
import com.deliciasperuanas.backend.repository.UsuarioRepository;
import com.deliciasperuanas.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LaboratorioControllerTest {
    private final UsuarioRepository usuarios=mock(UsuarioRepository.class);
    private final JwtService jwt=mock(JwtService.class);
    private final LaboratorioController lab=new LaboratorioController(
        usuarios,jwt,"jdbc:mysql://127.0.0.1:3312/delicias_laboratorio",8081);
    private UsernamePasswordAuthenticationToken auth(String rol) {
        return new UsernamePasswordAuthenticationToken("test@delicias.local",null,
            List.of(new SimpleGrantedAuthority("ROLE_"+rol)));
    }
    @Test void soportePuedeCambiarAlRolMozoSinModificarUsuarios() {
        Usuario mozo=new Usuario();
        mozo.setNombre("Mozo de prueba");
        mozo.setCorreo("mozo@delicias.local");
        mozo.setRol("MOZO");
        mozo.setActivo(true);
        when(usuarios.findByCorreo("mozo@delicias.local")).thenReturn(Optional.of(mozo));
        when(jwt.generarToken(mozo)).thenReturn("jwt_de_laboratorio");

        var respuesta=lab.perfil(new LaboratorioController.SolicitudPerfil("MOZO"),auth("SOPORTE_TI"));
        assertEquals("MOZO",respuesta.rol());
        assertEquals("mozo@delicias.local",respuesta.correo());
        assertEquals("jwt_de_laboratorio",respuesta.token());
        verify(usuarios,never()).save(any());
    }
    @Test void administradorDelRestauranteNoPuedeCrearSesionesDeEnsayo() {
        var ex=assertThrows(ResponseStatusException.class,
            ()->lab.perfil(new LaboratorioController.SolicitudPerfil("ADMIN"),auth("ADMIN")));
        assertEquals(403,ex.getStatusCode().value());
        verifyNoInteractions(jwt,usuarios);
    }
    @Test void soporteNoPuedeEmitirPerfilTecnicoDelegado() {
        var ex=assertThrows(ResponseStatusException.class,
            ()->lab.perfil(new LaboratorioController.SolicitudPerfil("SOPORTE_TI"),auth("SOPORTE_TI")));
        assertEquals(400,ex.getStatusCode().value());
    }
    @Test void clienteNoPuedeEmitirNingunPerfil() {
        var ex=assertThrows(ResponseStatusException.class,
            ()->lab.perfil(new LaboratorioController.SolicitudPerfil("CAJA"),auth("CLIENTE")));
        assertEquals(403,ex.getStatusCode().value());
    }
    @Test void controladorNoFuncionaEnBaseEquivocada() {
        var invalido=new LaboratorioController(usuarios,jwt,
            "jdbc:mysql://127.0.0.1:3311/delicias_peruanas",8081);
        var ex=assertThrows(ResponseStatusException.class,
            ()->invalido.perfil(new LaboratorioController.SolicitudPerfil("ADMIN"),auth("SOPORTE_TI")));
        assertEquals(403,ex.getStatusCode().value());
    }
}
