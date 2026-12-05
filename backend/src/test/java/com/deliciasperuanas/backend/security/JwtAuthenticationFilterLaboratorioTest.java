package com.deliciasperuanas.backend.security;

import com.deliciasperuanas.backend.config.LaboratorioAcceso;
import com.deliciasperuanas.backend.entity.Usuario;
import com.deliciasperuanas.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterLaboratorioTest {
    @AfterEach void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private Set<String> autoridades(boolean laboratorio) throws Exception {
        JwtService jwt = mock(JwtService.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        LaboratorioAcceso acceso = mock(LaboratorioAcceso.class);
        Usuario u = new Usuario();
        u.setCorreo("soporte@delicias.local");
        u.setRol("SOPORTE_TI");
        u.setActivo(true);
        when(jwt.esValido("jwt-prueba")).thenReturn(true);
        when(jwt.obtenerCorreo("jwt-prueba")).thenReturn(u.getCorreo());
        when(usuarios.findByCorreo(u.getCorreo())).thenReturn(Optional.of(u));
        when(acceso.tieneAccesoTotal(u)).thenReturn(laboratorio);
        JwtAuthenticationFilter filtro = new JwtAuthenticationFilter(jwt, usuarios, acceso);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/pedidos");
        request.addHeader("Authorization", "Bearer jwt-prueba");
        MockHttpServletResponse response = new MockHttpServletResponse();
        final Authentication[] actual = new Authentication[1];
        filtro.doFilter(request, response, (req, res) ->
                actual[0] = SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(actual[0]);
        return actual[0].getAuthorities().stream().map(Object::toString)
                .collect(Collectors.toSet());
    }

    @Test void laboratorioPermiteTodosLosRolesOperativos() throws Exception {
        Set<String> roles = autoridades(true);
        for (String esperado : Set.of("ROLE_SOPORTE_TI", "ROLE_ADMIN",
                "ROLE_MOZO", "ROLE_COCINERO", "ROLE_CAJA",
                "ROLE_SUPERVISOR", "ROLE_OPERADOR")) {
            assertTrue(roles.contains(esperado), "Falta " + esperado);
        }
    }

    @Test void soporteFueraDelLaboratorioConservaSoloSuRol() throws Exception {
        assertEquals(Set.of("ROLE_SOPORTE_TI"), autoridades(false));
    }
}
