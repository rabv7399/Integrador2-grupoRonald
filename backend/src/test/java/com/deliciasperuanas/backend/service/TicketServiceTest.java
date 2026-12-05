package com.deliciasperuanas.backend.service;

import com.deliciasperuanas.backend.dto.CrearTicketRequest;
import com.deliciasperuanas.backend.entity.*;
import com.deliciasperuanas.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {
 @Mock TicketRepository tickets;
 @Mock PrioridadRepository prioridades;
 @Mock EstadoTicketRepository estados;
 @Mock AsignadoARepository asignados;
 @Mock HistorialTicketRepository historial;
 @Mock UsuarioRepository usuarios;
 @InjectMocks TicketService servicio;

 @Test void crearTicketAsignaCodigoPrioridadEstadoYUsuario() {
  when(prioridades.findByNivelNombre("P1")).thenReturn(Optional.of(new Prioridad("P1","Crítico",15)));
  when(estados.findByNombreEstado("Abierto")).thenReturn(Optional.of(new EstadoTicket("Abierto")));
  when(tickets.saveAndFlush(any(Ticket.class))).thenAnswer(inv -> {
   Ticket t=inv.getArgument(0);ReflectionTestUtils.setField(t,"id",1L);
   ReflectionTestUtils.setField(t,"fechaRegistro",java.time.LocalDateTime.now());
   return t;
  });
  when(tickets.save(any(Ticket.class))).thenAnswer(inv->inv.getArgument(0));
  var creado=servicio.crear(new CrearTicketRequest("Error API","API","No responde", "P1"),"operador@test.pe");
  assertEquals("INC-000001",creado.codigo());
  assertEquals("P1",creado.prioridad());
  assertEquals("Abierto",creado.estado());
  assertEquals("operador@test.pe",creado.usuarioReporta());
  assertNotNull(creado.fechaRegistro());
  verify(tickets).saveAndFlush(any(Ticket.class));
 }

 @Test void gestionarTicketRegistraResponsableEstadoPrioridadEHistorial() {
  Ticket ticket=new Ticket();
  ReflectionTestUtils.setField(ticket,"id",7L);
  ReflectionTestUtils.setField(ticket,"fechaRegistro",java.time.LocalDateTime.now());
  ticket.setCodigo("INC-000007");
  ticket.setTitulo("Error en reservas");
  ticket.setDescripcion("No se puede reservar");
  ticket.setModuloAfectado("Reservas");
  ticket.setUsuarioReporta("cliente@test.pe");
  ticket.setEstado(new EstadoTicket("Abierto"));
  ticket.setPrioridad(new Prioridad("P3","Normal",240));
  var responsable=new AsignadoA("Mesa de ayuda",1,"Atención inicial");
  when(tickets.findById(7L)).thenReturn(Optional.of(ticket));
  when(estados.findByNombreEstado("En Diagnóstico"))
      .thenReturn(Optional.of(new EstadoTicket("En Diagnóstico")));
  when(prioridades.findByNivelNombre("P2"))
      .thenReturn(Optional.of(new Prioridad("P2","Alto",60)));
  when(asignados.findById(1L)).thenReturn(Optional.of(responsable));
  when(tickets.save(ticket)).thenReturn(ticket);

  var actualizado=servicio.actualizar(7L,
      new com.deliciasperuanas.backend.dto.ActualizarTicketRequest(
          "En Diagnóstico","P2",1L,"Se inició el análisis del servicio"),
      "admin@delicias.local");

  assertEquals("En Diagnóstico",actualizado.estado());
  assertEquals("P2",actualizado.prioridad());
  assertEquals("Mesa de ayuda",actualizado.asignadoA());
  var captor=org.mockito.ArgumentCaptor.forClass(HistorialTicket.class);
  verify(historial).save(captor.capture());
  assertEquals("Abierto",captor.getValue().getEstadoAnterior());
  assertEquals("En Diagnóstico",captor.getValue().getEstadoNuevo());
  assertEquals("admin@delicias.local",captor.getValue().getRealizadoPor());
 }

 @Test void noPermiteCerrarSinResolver() {
  Ticket ticket=new Ticket();
  ticket.setEstado(new EstadoTicket("Abierto"));
  ticket.setPrioridad(new Prioridad("P3","Normal",240));
  when(tickets.findById(7L)).thenReturn(Optional.of(ticket));
  var error=assertThrows(org.springframework.web.server.ResponseStatusException.class,
      ()->servicio.actualizar(7L,
          new com.deliciasperuanas.backend.dto.ActualizarTicketRequest(
              "Cerrado",null,null,"Se quiere saltar el procedimiento"),
          "admin@delicias.local"));
  assertEquals(409,error.getStatusCode().value());
  verify(historial,never()).save(any(HistorialTicket.class));
 }

 @Test void noExponeHistorialDeOtroUsuario() {
  Ticket ticket=new Ticket();
  ticket.setUsuarioReporta("cliente@delicias.local");
  when(tickets.findById(7L)).thenReturn(Optional.of(ticket));
  var error=assertThrows(org.springframework.web.server.ResponseStatusException.class,
      ()->servicio.historial(7L,"otro@delicias.local",false));
  assertEquals(403,error.getStatusCode().value());
 }

 @Test void bandejaTecnicaSoloMuestraIncidentesDelPersonal() {
  Ticket cliente=new Ticket();cliente.setCodigo("INC-000001");
  cliente.setUsuarioReporta("cliente@delicias.local");
  cliente.setEstado(new EstadoTicket("Abierto"));
  cliente.setPrioridad(new Prioridad("P3","Normal",240));
  Ticket mozo=new Ticket();mozo.setCodigo("INC-000002");
  mozo.setUsuarioReporta("mozo@delicias.local");
  mozo.setEstado(new EstadoTicket("Abierto"));
  mozo.setPrioridad(new Prioridad("P3","Normal",240));
  Usuario uc=new Usuario();uc.setCorreo("cliente@delicias.local");
  uc.setRol("CLIENTE");uc.setActivo(true);
  Usuario um=new Usuario();um.setCorreo("mozo@delicias.local");
  um.setRol("MOZO");um.setActivo(true);
  when(tickets.findAllByOrderByFechaRegistroDesc())
      .thenReturn(java.util.List.of(cliente,mozo));
  when(usuarios.findByCorreo("cliente@delicias.local")).thenReturn(Optional.of(uc));
  when(usuarios.findByCorreo("mozo@delicias.local")).thenReturn(Optional.of(um));
  var bandeja=servicio.listar();
  assertEquals(1,bandeja.size());
  assertEquals("INC-000002",bandeja.get(0).codigo());
 }

}