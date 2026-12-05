package com.deliciasperuanas.backend.controller;

import com.deliciasperuanas.backend.entity.Reserva;
import com.deliciasperuanas.backend.entity.Mesa;
import com.deliciasperuanas.backend.repository.MesaRepository;
import org.springframework.security.core.Authentication;
import com.deliciasperuanas.backend.service.ReservaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final MesaRepository mesas;

    public ReservaController(ReservaService reservaService, MesaRepository mesas) {
        this.reservaService = reservaService;
        this.mesas = mesas;
    }

    /** Solo se exponen referencias de mesas para solicitar reserva, no datos de operación. */
    @GetMapping("/mesas")
    public List<Map<String, Object>> mesasParaReserva() {
        return mesas.findAll().stream().map(m -> Map.<String, Object>of(
            "id", m.getId(), "numero", m.getNumero(), "capacidad", m.getCapacidad())).toList();
    }

    @GetMapping
    public List<Reserva> listar() {
        return reservaService.listar();
    }

    @GetMapping("/{id}")
    public Reserva buscarPorId(@PathVariable Long id) {
        return reservaService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Reserva> crear(@RequestBody Reserva reserva, Authentication auth) {
        // El cliente no puede registrar reservas con el nombre de otro usuario.
        if (auth.getAuthorities().stream().anyMatch(a -> "ROLE_CLIENTE".equals(a.getAuthority()))) {
            reserva.setCliente(auth.getName());
        }
        // El usuario no puede autoasignar estados confirmados desde JSON.
        reserva.setEstado("PENDIENTE");
        Reserva nueva = reservaService.guardar(reserva);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        reservaService.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}