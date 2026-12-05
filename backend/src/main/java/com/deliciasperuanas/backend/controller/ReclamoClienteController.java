package com.deliciasperuanas.backend.controller;

import com.deliciasperuanas.backend.dto.*;
import com.deliciasperuanas.backend.service.ReclamoClienteService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Reclamos de clientes: no se consultan desde /api/incidentes ni desde soporte técnico.
 */
@RestController
@RequestMapping("/api/reclamos")
public class ReclamoClienteController {
    private final ReclamoClienteService servicio;
    public ReclamoClienteController(ReclamoClienteService servicio){this.servicio=servicio;}
    @PostMapping
    public ResponseEntity<ReclamoResponse> crear(@Valid @RequestBody CrearReclamoRequest solicitud,
            Authentication usuario){
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(servicio.crear(solicitud,usuario.getName()));
    }
    @GetMapping("/mios")
    public List<ReclamoResponse> mios(Authentication usuario){
        return servicio.mios(usuario.getName());
    }
    @GetMapping
    public List<ReclamoResponse> listar(Authentication usuario){
        return servicio.listar(usuario.getName());
    }
    @GetMapping("/{id}/historial")
    public List<HistorialReclamoResponse> historial(@PathVariable Long id,
            Authentication usuario){
        return servicio.historial(id,usuario.getName());
    }
    @PatchMapping("/{id}")
    public ReclamoResponse actualizar(@PathVariable Long id,
            @Valid @RequestBody ActualizarReclamoRequest solicitud,
            Authentication usuario){
        return servicio.actualizar(id,solicitud,usuario.getName());
    }
}
