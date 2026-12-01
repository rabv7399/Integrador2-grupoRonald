package com.deliciasperuanas.backend.dto;

import com.deliciasperuanas.backend.entity.HistorialTicket;
import java.time.LocalDateTime;

public record HistorialTicketResponse(Long id, LocalDateTime fecha, String estadoAnterior,
  String estadoNuevo, String responsable, String observacion, String actualizadoPor) {
  public static HistorialTicketResponse from(HistorialTicket h) {
    return new HistorialTicketResponse(h.getId(),h.getFecha(),h.getEstadoAnterior(),
      h.getEstadoNuevo(),h.getResponsable(),h.getObservacion(),h.getActualizadoPor());
  }
}
