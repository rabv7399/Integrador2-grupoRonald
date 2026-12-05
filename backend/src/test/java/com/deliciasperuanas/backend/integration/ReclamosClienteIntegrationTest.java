package com.deliciasperuanas.backend.integration;

import com.deliciasperuanas.backend.entity.Usuario;
import com.deliciasperuanas.backend.repository.*;
import com.deliciasperuanas.backend.security.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ReclamosClienteIntegrationTest {
    private static final String JWT;
    static {
        byte[] bytes=new byte[32];new SecureRandom().nextBytes(bytes);
        JWT=Base64.getEncoder().encodeToString(bytes);
    }
    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry props){
        props.add("spring.datasource.url",()->
            "jdbc:h2:mem:reclamos_integracion;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        props.add("spring.datasource.driver-class-name",()->"org.h2.Driver");
        props.add("spring.datasource.username",()->"sa");
        props.add("spring.datasource.password",()->"");
        props.add("spring.jpa.hibernate.ddl-auto",()->"create-drop");
        props.add("jwt.secret",()->JWT);
        props.add("jwt.expiration-ms",()->"3600000");
    }
    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;
    @Autowired ObjectMapper json;
    @Autowired ReclamoClienteRepository reclamos;
    @Autowired HistorialReclamoRepository historial;
    String cliente,otroCliente,admin,soporte,mozo;
    private String alta(String rol,String correo){
        Usuario u=new Usuario();
        u.setNombre(rol);u.setCorreo(correo);
        u.setRol(rol);u.setActivo(true);
        u.setPassword(encoder.encode("ClaveUnitaria123!"));
        return jwt.generarToken(usuarios.saveAndFlush(u));
    }
    @BeforeEach
    void preparar(){
        historial.deleteAll();
        reclamos.deleteAll();
        usuarios.deleteAll();
        cliente=alta("CLIENTE","cliente.rec@delicias.local");
        otroCliente=alta("CLIENTE","otro.rec@delicias.local");
        admin=alta("ADMIN","admin.rec@delicias.local");
        soporte=alta("SOPORTE_TI","soporte.rec@delicias.local");
        mozo=alta("MOZO","mozo.rec@delicias.local");
    }
    private Long registrarReclamo() throws Exception{
        String payload="{\"titulo\":\"Pedido recibido con retraso\","
            +"\"motivo\":\"PEDIDO\",\"descripcion\":\"Solicito una respuesta por la demora en atención\"}";
        var result=mvc.perform(post("/api/reclamos")
                    .header("Authorization","Bearer "+cliente)
                    .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value(org.hamcrest.Matchers.startsWith("REC-")))
                .andExpect(jsonPath("$.estado").value("Pendiente"))
                .andReturn();
        JsonNode node=json.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }
    @Test
    void clienteGeneraReclamoRestauranteYSoporteNoPuedeVerlo() throws Exception {
        Long id=registrarReclamo();
        mvc.perform(get("/api/reclamos/mios").header("Authorization","Bearer "+cliente))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].motivo").value("PEDIDO"));
        mvc.perform(get("/api/reclamos").header("Authorization","Bearer "+admin))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(id.intValue()));
        mvc.perform(get("/api/reclamos").header("Authorization","Bearer "+soporte))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/reclamos/"+id+"/historial").header("Authorization","Bearer "+soporte))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/reclamos/"+id+"/historial").header("Authorization","Bearer "+otroCliente))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/reclamos/"+id+"/historial").header("Authorization","Bearer "+cliente))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].estadoNuevo").value("Pendiente"));
    }
    @Test
    void restauranteResuelveYCierraReclamoConHistorial() throws Exception {
        Long id=registrarReclamo();
        for(String estado:new String[]{"En atención","Resuelto","Cerrado"}){
            String payload="{\"estado\":\""+estado+"\",\"comentario\":\"Acción registrada por el restaurante\"}";
            mvc.perform(patch("/api/reclamos/"+id)
                .header("Authorization","Bearer "+admin)
                .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(estado));
        }
        mvc.perform(get("/api/reclamos/"+id+"/historial").header("Authorization","Bearer "+cliente))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(4));
        mvc.perform(patch("/api/reclamos/"+id)
            .header("Authorization","Bearer "+admin)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"estado\":\"Cerrado\",\"comentario\":\"Intento de edición posterior\"}"))
            .andExpect(status().isConflict());
    }
    @Test
    void clienteNoPuedeGestionarIncidentesTecnicosNiPersonalAbrirReclamos() throws Exception {
        mvc.perform(get("/api/incidentes/mios")
            .header("Authorization","Bearer "+cliente))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/incidentes")
            .header("Authorization","Bearer "+cliente)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"titulo\":\"Fallo de ejemplo\",\"moduloAfectado\":\"Caja\",\"descripcion\":\"Prueba controlada\",\"prioridad\":\"P3\"}"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/reclamos")
            .header("Authorization","Bearer "+mozo)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"titulo\":\"Queja de prueba\",\"motivo\":\"OTRO\",\"descripcion\":\"Prueba de tipo incorrecto\"}"))
            .andExpect(status().isForbidden());
        mvc.perform(patch("/api/reclamos/10")
            .header("Authorization","Bearer "+soporte)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"estado\":\"Cerrado\",\"comentario\":\"No permitido\"}"))
            .andExpect(status().isForbidden());
    }
}
