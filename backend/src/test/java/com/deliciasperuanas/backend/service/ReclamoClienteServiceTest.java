package com.deliciasperuanas.backend.service;

import com.deliciasperuanas.backend.dto.ActualizarReclamoRequest;
import com.deliciasperuanas.backend.entity.Usuario;
import com.deliciasperuanas.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReclamoClienteServiceTest {
    @Mock ReclamoClienteRepository reclamos;
    @Mock HistorialReclamoRepository historial;
    @Mock UsuarioRepository usuarios;
    @InjectMocks ReclamoClienteService servicio;

    private Usuario usuario(String rol){
        Usuario u=new Usuario();
        u.setCorreo("soporte@delicias.local");
        u.setRol(rol);u.setActivo(true);
        return u;
    }
    @Test void soporteNoLeeReclamosInclusoConPermisosAmpliadosEnJwt(){
        when(usuarios.findByCorreo("soporte@delicias.local"))
            .thenReturn(Optional.of(usuario("SOPORTE_TI")));
        var error=assertThrows(ResponseStatusException.class,
            ()->servicio.listar("soporte@delicias.local"));
        assertEquals(403,error.getStatusCode().value());
        verifyNoInteractions(reclamos);
    }
    @Test void soporteNoModificaReclamosAunqueConozcaElId(){
        when(usuarios.findByCorreo("soporte@delicias.local"))
            .thenReturn(Optional.of(usuario("SOPORTE_TI")));
        var error=assertThrows(ResponseStatusException.class,
            ()->servicio.actualizar(1L,new ActualizarReclamoRequest(
                "Cerrado","No corresponde al soporte técnico"),"soporte@delicias.local"));
        assertEquals(403,error.getStatusCode().value());
        verifyNoInteractions(reclamos);
    }
}
