package com.deliciasperuanas.backend.integration;

import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;

import com.deliciasperuanas.backend.entity.Usuario;
import com.deliciasperuanas.backend.repository.UsuarioRepository;
import com.deliciasperuanas.backend.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    private static final String TEST_SECRET;

    static {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        TEST_SECRET = Base64.getEncoder().encodeToString(bytes);
    }

    @DynamicPropertySource
    static void propiedadesPrueba(DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:delicias_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE"
        );

        registry.add(
                "spring.datasource.driver-class-name",
                () -> "org.h2.Driver"
        );

        registry.add(
                "spring.datasource.username",
                () -> "sa"
        );

        registry.add(
                "spring.datasource.password",
                () -> ""
        );

        registry.add(
                "spring.jpa.hibernate.ddl-auto",
                () -> "create-drop"
        );

        registry.add(
                "spring.jpa.show-sql",
                () -> "false"
        );

        registry.add(
                "jwt.secret",
                () -> TEST_SECRET
        );

        registry.add(
                "jwt.expiration-ms",
                () -> "3600000"
        );

        registry.add(
                "cors.allowed-origins",
                () -> "http://localhost:5500"
        );
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private com.deliciasperuanas.backend.repository.MesaRepository mesaRepository;

    private Usuario cliente;
    private String tokenCliente;

    @BeforeEach
    void prepararUsuario() {

        usuarioRepository.deleteAll();

        cliente = new Usuario();
        cliente.setNombre("Cliente Integracion");
        cliente.setCorreo("cliente.integration@deliciasperuanas.pe");
        cliente.setTelefono("987654321");
        cliente.setPassword(
                passwordEncoder.encode("TestPassword123!")
        );
        cliente.setRol("CLIENTE");
        cliente.setActivo(true);

        cliente = usuarioRepository.save(cliente);

        tokenCliente = jwtService.generarToken(cliente);
    }

    @Test
    void poolHikariDebeAplicarLimitesConfigurados() {
        HikariDataSource hikari = (HikariDataSource) dataSource;
        assertEquals(5, hikari.getMaximumPoolSize());
        assertEquals(1, hikari.getMinimumIdle());
        assertEquals(30000, hikari.getConnectionTimeout());
    }

    @Test
    void consultaPublicaCategoriasSinTokenDebeRetornar200()
            throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk());
    }

    @Test
    void consultaPublicaProductosSinTokenDebeRetornar200()
            throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }

    @Test
    void operacionesAdministrativasSinTokenSiguenProtegidas()
            throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Sin permiso\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/mesas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void portalPublicoCargaSinToken() throws Exception {
        mockMvc.perform(get("/portal/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Delicias Peruanas")));
    }

    @Test
    void clienteConJwtValidoPuedeConsultarCategorias()
            throws Exception {

        mockMvc.perform(
                        get("/api/categorias")
                                .header(
                                        "Authorization",
                                        "Bearer " + tokenCliente
                                )
                )
                .andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeCrearCategoriaDebeRetornar403()
            throws Exception {

        String json = """
                {
                    "nombre": "Categoria Integracion",
                    "tipo": "PRUEBA",
                    "descripcion": "Prueba RBAC"
                }
                """;

        mockMvc.perform(
                        post("/api/categorias")
                                .header(
                                        "Authorization",
                                        "Bearer " + tokenCliente
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void loginConCredencialesValidasDebeRetornarToken()
            throws Exception {

        String json = """
                {
                    "correo": "cliente.integration@deliciasperuanas.pe",
                    "password": "TestPassword123!"
                }
                """;

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }

    @Test
    void consultaMesasSinTokenDebeRetornar401() throws Exception {
        mockMvc.perform(get("/api/mesas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeConsultarMesasDebeRetornar403() throws Exception {
        mockMvc.perform(get("/api/mesas")
                        .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
    }

    @Test
    void administradorPuedeConsultarMesasConJwt() throws Exception {
        comprobarConsultaMesas("ADMIN");
    }

    @Test
    void operadorPuedeConsultarMesasConJwt() throws Exception {
        comprobarConsultaMesas("OPERADOR");
    }

    private void comprobarConsultaMesas(String rol) throws Exception {
        com.deliciasperuanas.backend.entity.Mesa mesa =
                new com.deliciasperuanas.backend.entity.Mesa();
        mesa.setNumero(901);
        mesa.setCapacidad(4);
        mesa = mesaRepository.save(mesa);
        try {
            cliente.setRol(rol);
            cliente = usuarioRepository.saveAndFlush(cliente);
            String token = jwtService.generarToken(cliente);
            mockMvc.perform(get("/api/mesas")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.numero == 901)].capacidad")
                            .value(org.hamcrest.Matchers.hasItem(4)));
        } finally {
            mesaRepository.deleteById(mesa.getId());
        }
    }

    @Test
    void especificacionOpenApiDocumentaRutasYJwt() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Delicias Peruanas API"))
                .andExpect(jsonPath("$.paths['/api/categorias'].get").exists())
                .andExpect(jsonPath("$.paths['/api/productos'].get").exists())
                .andExpect(jsonPath("$.paths['/api/mesas'].get").exists())
                .andExpect(jsonPath("$.paths['/api/reservas'].post").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").isEmpty());
    }

    @Test
    void interfazSwaggerPuedeCargarseSinToken() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Swagger UI")));
    }

    @Test
    void configuracionSwaggerPuedeConsultarseSinToken() throws Exception {
        mockMvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("/v3/api-docs"));
    }

    private String tokenParaRol(String rol, String correo) {
        Usuario u = new Usuario();
        u.setNombre(rol);
        u.setCorreo(correo);
        u.setPassword(passwordEncoder.encode("ClaveDePruebaSegura123!"));
        u.setRol(rol);
        u.setActivo(true);
        return jwtService.generarToken(usuarioRepository.save(u));
    }

    @Test
    void soloSoporteTiPuedeUsarHerramientasTecnicas() throws Exception {
        String admin = tokenParaRol("ADMIN", "admin.seguridad@delicias.local");
        String soporte = tokenParaRol("SOPORTE_TI", "ti.seguridad@delicias.local");

        mockMvc.perform(get("/tecnico/index.html"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/tecnico/index.html")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/tecnico/index.html")
                .header("Authorization", "Bearer " + admin))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/tecnico/index.html")
                .header("Authorization", "Bearer " + soporte))
                .andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeEntrarPanelOperativoAunqueEsteAutenticado() throws Exception {
        String admin = tokenParaRol("ADMIN", "admin.panel@delicias.local");
        String soporte = tokenParaRol("SOPORTE_TI", "ti.panel@delicias.local");
        mockMvc.perform(get("/api/panel-interno/acceso"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/panel-interno/acceso")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/panel-interno/acceso")
                .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/panel-interno/acceso")
                .header("Authorization", "Bearer " + soporte))
                .andExpect(status().isOk());
        mockMvc.perform(get("/cliente/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void soloSoporteTiGestionaIncidentesYAdminDelRestauranteNo() throws Exception {
        String admin = tokenParaRol("ADMIN", "admin.incidentes@delicias.local");
        String soporte = tokenParaRol("SOPORTE_TI", "ti.incidentes@delicias.local");
        mockMvc.perform(get("/api/incidentes")
                .header("Authorization", "Bearer " + admin))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/incidentes/responsables")
                .header("Authorization", "Bearer " + admin))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/incidentes/1")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\":\"Resuelto\",\"comentario\":\"No autorizado\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/incidentes")
                .header("Authorization", "Bearer " + soporte))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/incidentes/responsables")
                .header("Authorization", "Bearer " + soporte))
                .andExpect(status().isOk());
    }

    @Test
    void clienteConsultaMesasParaReservarSinAccederAGestionInterna() throws Exception {
        mockMvc.perform(get("/api/reservas/mesas")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/mesas")
                .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
    }

    @Test
    void clientesNoPuedenConsultarNiGestionarIncidentesTecnicos() throws Exception {
        mockMvc.perform(get("/api/incidentes/mios")
                .header("Authorization","Bearer "+tokenCliente))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/incidentes")
                .header("Authorization","Bearer "+tokenCliente))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/incidentes/responsables")
                .header("Authorization","Bearer "+tokenCliente))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/incidentes/1")
                .header("Authorization","Bearer "+tokenCliente)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\":\"Cerrado\",\"comentario\":\"Intento sin permiso\"}"))
                .andExpect(status().isForbidden());
    }

}
