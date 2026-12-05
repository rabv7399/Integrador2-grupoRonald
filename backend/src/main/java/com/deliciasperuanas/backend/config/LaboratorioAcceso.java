package com.deliciasperuanas.backend.config;

import com.deliciasperuanas.backend.entity.Usuario;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Los permisos completos solo existen en el laboratorio TI aislado.
 * No se asignan a SOPORTE_TI en los perfiles del restaurante.
 */
@Component
public class LaboratorioAcceso {
    private final Environment environment;

    public LaboratorioAcceso(Environment environment) {
        this.environment = environment;
    }

    public boolean tieneAccesoTotal(Usuario usuario) {
        if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())
                || !"SOPORTE_TI".equals(usuario.getRol())
                || !"soporte@delicias.local".equalsIgnoreCase(usuario.getCorreo())) {
            return false;
        }
        String[] perfiles = environment.getActiveProfiles();
        return perfiles.length == 1 && "laboratorio".equals(perfiles[0])
                && "jdbc:mysql://127.0.0.1:3312/delicias_laboratorio"
                    .equals(environment.getProperty("DB_URL"))
                && "8081".equals(environment.getProperty("PORT"))
                && "127.0.0.1".equals(environment.getProperty("SERVER_ADDRESS"));
    }
}
