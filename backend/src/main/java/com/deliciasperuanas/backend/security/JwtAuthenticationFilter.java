package com.deliciasperuanas.backend.security;

import com.deliciasperuanas.backend.entity.Usuario;
import com.deliciasperuanas.backend.config.LaboratorioAcceso;
import com.deliciasperuanas.backend.repository.UsuarioRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final LaboratorioAcceso laboratorioAcceso;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuarioRepository usuarioRepository,
            LaboratorioAcceso laboratorioAcceso
    ) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.laboratorioAcceso = laboratorioAcceso;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization == null ||
                !authorization.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);

        try {
            if (jwtService.esValido(token)
                    && SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                String correo = jwtService.obtenerCorreo(token);

                Usuario usuario = usuarioRepository
                        .findByCorreo(correo)
                        .orElse(null);

                if (usuario != null &&
                        Boolean.TRUE.equals(usuario.getActivo())) {

                    List<SimpleGrantedAuthority> permisos = new ArrayList<>();
                    permisos.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol()));
                    // El mismo usuario técnico opera como todos los perfiles solo
                    // en el servidor y la base de datos exclusivos del laboratorio.
                    if (laboratorioAcceso.tieneAccesoTotal(usuario)) {
                        for (String perfil : List.of(
                                "ADMIN", "MOZO", "COCINERO", "CAJA",
                                "SUPERVISOR", "OPERADOR")) {
                            permisos.add(new SimpleGrantedAuthority("ROLE_" + perfil));
                        }
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    usuario.getCorreo(),
                                    null,
                                    permisos
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }
        } catch (Exception ignored) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}