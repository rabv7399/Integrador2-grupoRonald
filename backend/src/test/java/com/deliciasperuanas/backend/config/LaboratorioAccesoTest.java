package com.deliciasperuanas.backend.config;

import com.deliciasperuanas.backend.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import static org.junit.jupiter.api.Assertions.*;

class LaboratorioAccesoTest {
    private Usuario soporte() {
        Usuario u = new Usuario();
        u.setCorreo("soporte@delicias.local");
        u.setRol("SOPORTE_TI");
        u.setActivo(true);
        return u;
    }

    private MockEnvironment entornoCorrecto() {
        MockEnvironment e = new MockEnvironment()
                .withProperty("DB_URL", "jdbc:mysql://127.0.0.1:3312/delicias_laboratorio")
                .withProperty("PORT", "8081")
                .withProperty("SERVER_ADDRESS", "127.0.0.1");
        e.setActiveProfiles("laboratorio");
        return e;
    }

    @Test void soporteEsPrivilegiadoSoloEnLaboratorioExacto() {
        assertTrue(new LaboratorioAcceso(entornoCorrecto()).tieneAccesoTotal(soporte()));
    }

    @Test void soporteNoEsPrivilegiadoEnProduccion() {
        MockEnvironment e = entornoCorrecto();
        e.setActiveProfiles("local");
        assertFalse(new LaboratorioAcceso(e).tieneAccesoTotal(soporte()));
    }

    @Test void soporteNoEsPrivilegiadoConBaseDelRestaurante() {
        MockEnvironment e = entornoCorrecto()
                .withProperty("DB_URL", "jdbc:mysql://127.0.0.1:3311/delicias_peruanas");
        assertFalse(new LaboratorioAcceso(e).tieneAccesoTotal(soporte()));
    }

    @Test void soporteNoEsPrivilegiadoConPuertosIncorrectos() {
        MockEnvironment e = entornoCorrecto().withProperty("PORT", "8080");
        assertFalse(new LaboratorioAcceso(e).tieneAccesoTotal(soporte()));
    }

    @Test void unClienteNuncaTieneAccesoTotal() {
        Usuario cliente = soporte();
        cliente.setRol("CLIENTE");
        assertFalse(new LaboratorioAcceso(entornoCorrecto()).tieneAccesoTotal(cliente));
    }

    @Test void otroUsuarioDeSoporteNoRecibeEscalamiento() {
        Usuario u = soporte();
        u.setCorreo("usuario@delicias.local");
        assertFalse(new LaboratorioAcceso(entornoCorrecto()).tieneAccesoTotal(u));
    }

    @Test void noSeCombinanOtrosPerfiles() {
        MockEnvironment e = entornoCorrecto();
        e.setActiveProfiles("laboratorio", "local");
        assertFalse(new LaboratorioAcceso(e).tieneAccesoTotal(soporte()));
    }
}
