package com.deliciasperuanas.backend.service;

import com.deliciasperuanas.backend.dto.*;
import com.deliciasperuanas.backend.entity.*;
import com.deliciasperuanas.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class TicketService {
 private final TicketRepository tickets;
 private final PrioridadRepository prioridades;
 private final EstadoTicketRepository estados;
 private final AsignadoARepository asignados;
 private final HistorialTicketRepository historial;

 public TicketService(TicketRepository tickets, PrioridadRepository prioridades,
                      EstadoTicketRepository estados, AsignadoARepository asignados,
                      HistorialTicketRepository historial) {
  this.tickets=tickets; this.prioridades=prioridades; this.estados=estados;
  this.asignados=asignados; this.historial=historial;
 }

 @Transactional
 public TicketResponse crear(CrearTicketRequest request,String usuario) {
  Prioridad prioridad=prioridades.findByNivelNombre(request.prioridad())
   .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Prioridad no registrada"));
  EstadoTicket abierto=estados.findByNombreEstado("Abierto")
   .orElseThrow(()->new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Estado inicial no configurado"));
  Ticket t=new Ticket();
  t.setTitulo(request.titulo().trim());
  t.setModuloAfectado(request.moduloAfectado().trim());
  t.setDescripcion(request.descripcion().trim());
  t.setPrioridad(prioridad); t.setEstado(abierto); t.setUsuarioReporta(usuario);
  t=tickets.saveAndFlush(t);
  t.setCodigo(String.format("INC-%06d",t.getId()));
  return TicketResponse.from(tickets.save(t));
 }

 @Transactional(readOnly=true)
 public List<TicketResponse> listar() {
  return tickets.findAllByOrderByFechaRegistroDesc().stream().map(TicketResponse::from).toList();
 }

 @Transactional(readOnly=true)
 public List<ResponsableResponse> responsables() {
  return asignados.findAll().stream()
   .sorted(Comparator.comparing(AsignadoA::getNivelSoporte).thenComparing(AsignadoA::getId))
   .map(ResponsableResponse::from).toList();
 }

 @Transactional(readOnly=true)
 public List<HistorialTicketResponse> obtenerHistorial(Long id) {
  if(!tickets.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket no encontrado");
  return historial.findByTicketIdOrderByFechaAsc(id).stream().map(HistorialTicketResponse::from).toList();
 }

 @Transactional
 public TicketResponse gestionar(Long id, ActualizarTicketRequest request, String usuario) {
  Ticket t=tickets.findById(id).orElseThrow(
   ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket no encontrado"));
  String origen=t.getEstado().getNombreEstado();
  String destino=request.estado().trim();
  String observacion=request.observacion().trim();
  if(observacion.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Debe registrar diagnóstico o solución");
  Map<String,Set<String>> permitidas=Map.of(
   "Abierto",Set.of("En Diagnóstico"),
   "En Diagnóstico",Set.of("Resuelto"),
   "Resuelto",Set.of("Cerrado","En Diagnóstico"),
   "Cerrado",Set.of("En Diagnóstico")
  );
  if(!permitidas.getOrDefault(origen,Set.of()).contains(destino)) {
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Transición no permitida: "+origen+" a "+destino);
  }
  EstadoTicket siguiente=estados.findByNombreEstado(destino).orElseThrow(
   ()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Estado no configurado"));
  AsignadoA responsable=asignados.findById(request.responsableId()).orElseThrow(
   ()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Responsable no encontrado"));
  t.setEstado(siguiente);
  t.setAsignadoA(responsable);
  tickets.save(t);
  historial.save(new HistorialTicket(t,origen,destino,responsable.getNombreResponsable(),observacion,usuario));
  return TicketResponse.from(t);
 }
}
