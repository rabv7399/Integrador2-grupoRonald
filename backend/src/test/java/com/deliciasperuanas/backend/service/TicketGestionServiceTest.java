package com.deliciasperuanas.backend.service;

import com.deliciasperuanas.backend.dto.ActualizarTicketRequest;
import com.deliciasperuanas.backend.entity.*;
import com.deliciasperuanas.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketGestionServiceTest {
 @Mock TicketRepository tickets;
 @Mock PrioridadRepository prioridades;
 @Mock EstadoTicketRepository estados;
 @Mock AsignadoARepository asignados;
 @Mock HistorialTicketRepository historial;
 @InjectMocks TicketService servicio;

 @Test
 void permiteAsignarYPasarADiagnosticoConAuditoria() {
  Ticket t=new Ticket();
  t.setTitulo("Error en reservas");
  t.setEstado(new EstadoTicket("Abierto"));
  t.setPrioridad(new Prioridad("P1","Crítico",15));
  when(tickets.findById(4L)).thenReturn(Optional.of(t));
  when(estados.findByNombreEstado("En Diagnóstico")).thenReturn(Optional.of(new EstadoTicket("En Diagnóstico")));
  when(asignados.findById(1L)).thenReturn(Optional.of(new AsignadoA("Mesa de ayuda",1,"Atención inicial")));
  var r=servicio.gestionar(4L,new ActualizarTicketRequest("En Diagnóstico",1L,"Revisión inicial del log"),"operador.s14@prueba.local");
  assertEquals("En Diagnóstico",r.estado());
  assertEquals("Mesa de ayuda",r.asignadoA());
  verify(tickets).save(t);
  verify(historial).save(any(HistorialTicket.class));
 }
 @Test
 void impideCerrarDirectamenteUnTicketAbierto() {
  Ticket t=new Ticket();t.setEstado(new EstadoTicket("Abierto"));
  when(tickets.findById(4L)).thenReturn(Optional.of(t));
  assertThrows(ResponseStatusException.class,()->
   servicio.gestionar(4L,new ActualizarTicketRequest("Cerrado",1L,"Intento sin diagnostico"),"operador.s14@prueba.local"));
  verify(historial,never()).save(any());
 }
}
