package com.deliciasperuanas.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import static org.junit.jupiter.api.Assertions.*;

class LaboratorioEnvironmentGuardTest {
    private final LaboratorioEnvironmentGuard guard=new LaboratorioEnvironmentGuard();

    @Test void bloqueaLaboratorioApuntandoALaBaseDelRestaurante() {
        MockEnvironment e=new MockEnvironment()
            .withProperty("DB_URL","jdbc:mysql://127.0.0.1:3311/delicias_peruanas")
            .withProperty("PORT","8081")
            .withProperty("SERVER_ADDRESS","127.0.0.1");
        e.setActiveProfiles("laboratorio");
        assertThrows(IllegalStateException.class,
            () -> guard.postProcessEnvironment(e,null));
    }
    @Test void bloqueaLaboratorioSiUsaPuertoDeProduccion() {
        MockEnvironment e=new MockEnvironment()
            .withProperty("DB_URL","jdbc:mysql://127.0.0.1:3312/delicias_laboratorio")
            .withProperty("PORT","8080")
            .withProperty("SERVER_ADDRESS","127.0.0.1");
        e.setActiveProfiles("laboratorio");
        assertThrows(IllegalStateException.class,
            () -> guard.postProcessEnvironment(e,null));
    }
    @Test void bloqueaCombinarLaboratorioConLocal() {
        MockEnvironment e=new MockEnvironment()
            .withProperty("DB_URL","jdbc:mysql://127.0.0.1:3312/delicias_laboratorio")
            .withProperty("PORT","8081")
            .withProperty("SERVER_ADDRESS","127.0.0.1");
        e.setActiveProfiles("laboratorio","local");
        assertThrows(IllegalStateException.class,
            () -> guard.postProcessEnvironment(e,null));
    }
    @Test void aceptaConfiguracionExactaAislada() {
        MockEnvironment e=new MockEnvironment()
            .withProperty("DB_URL","jdbc:mysql://127.0.0.1:3312/delicias_laboratorio")
            .withProperty("PORT","8081")
            .withProperty("SERVER_ADDRESS","127.0.0.1");
        e.setActiveProfiles("laboratorio");
        assertDoesNotThrow(() -> guard.postProcessEnvironment(e,null));
    }
}
