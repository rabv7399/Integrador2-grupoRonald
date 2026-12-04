package com.deliciasperuanas.backend.dto;

import com.deliciasperuanas.backend.entity.HistorialTicket;
import java.time.LocalDateTime;

public record HistorialTicketResponse(
    Long id, Long ticketId, LocalDateTime fechaCambio,
    String estadoAnterior, String estadoNuevo,
    String prioridadAnterior, String prioridadNueva,
    String responsableAnterior, String responsableNuevo,
    String comentario, String realizadoPor
) {
    public static HistorialTicketResponse from(HistorialTicket h){
        return new HistorialTicketResponse(
            h.getId(),h.getTicket().getId(),h.getFechaCambio(),
            h.getEstadoAnterior(),h.getEstadoNuevo(),
            h.getPrioridadAnterior(),h.getPrioridadNueva(),
            h.getResponsableAnterior(),h.getResponsableNuevo(),
            h.getComentario(),h.getRealizadoPor()
        );
    }
}
