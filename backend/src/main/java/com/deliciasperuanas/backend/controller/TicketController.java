package com.deliciasperuanas.backend.controller;

import com.deliciasperuanas.backend.dto.*;
import com.deliciasperuanas.backend.entity.AsignadoA;
import com.deliciasperuanas.backend.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/incidentes")
public class TicketController {
    private final TicketService servicio;
    public TicketController(TicketService servicio){this.servicio=servicio;}

    @PostMapping
    public ResponseEntity<TicketResponse> crear(@Valid @RequestBody CrearTicketRequest solicitud,
                                                  Authentication usuario){
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(solicitud,usuario.getName()));
    }

    /** Listado completo exclusivo del equipo de gestión. */
    @GetMapping
    public List<TicketResponse> listar(){return servicio.listar();}

    /** Los usuarios finales solo pueden consultar sus propios incidentes. */
    @GetMapping("/mios")
    public List<TicketResponse> mios(Authentication usuario){
        return servicio.listarPropios(usuario.getName());
    }

    @GetMapping("/responsables")
    public List<AsignadoA> responsables(){
        return servicio.responsables();
    }

    @GetMapping("/{id}/historial")
    public List<HistorialTicketResponse> historial(@PathVariable Long id,Authentication usuario){
        boolean gestor=usuario.getAuthorities().stream().anyMatch(a->
            "ROLE_ADMIN".equals(a.getAuthority())||"ROLE_OPERADOR".equals(a.getAuthority()));
        return servicio.historial(id,usuario.getName(),gestor);
    }

    @PatchMapping("/{id}")
    public TicketResponse actualizar(@PathVariable Long id,
            @Valid @RequestBody ActualizarTicketRequest solicitud,Authentication usuario){
        return servicio.actualizar(id,solicitud,usuario.getName());
    }
}
