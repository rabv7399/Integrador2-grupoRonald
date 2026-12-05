package com.deliciasperuanas.backend.config;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import java.util.Arrays;

/**
 * Bloquea el perfil laboratorio ANTES de que Hibernate abra la conexion.
 * Evita que una configuracion accidental apunte a la BD del restaurante.
 */
public final class LaboratorioEnvironmentGuard implements EnvironmentPostProcessor {
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment env, SpringApplication app) {
        if (!Arrays.asList(env.getActiveProfiles()).contains("laboratorio")) return;
        if (Arrays.asList(env.getActiveProfiles()).size() != 1) {
            throw new IllegalStateException("El perfil laboratorio debe ejecutarse solo, sin otros perfiles");
        }
        String url=env.getProperty("DB_URL","");
        if (!"jdbc:mysql://127.0.0.1:3312/delicias_laboratorio".equals(url)) {
            throw new IllegalStateException(
                "LABORATORIO BLOQUEADO: DB_URL debe ser MySQL 127.0.0.1:3312/delicias_laboratorio");
        }
        if (!"8081".equals(env.getProperty("PORT",""))) {
            throw new IllegalStateException("LABORATORIO BLOQUEADO: PORT debe ser 8081");
        }
        if (!"127.0.0.1".equals(env.getProperty("SERVER_ADDRESS",""))) {
            throw new IllegalStateException(
                "LABORATORIO BLOQUEADO: SERVER_ADDRESS debe ser 127.0.0.1");
        }
    }
}
