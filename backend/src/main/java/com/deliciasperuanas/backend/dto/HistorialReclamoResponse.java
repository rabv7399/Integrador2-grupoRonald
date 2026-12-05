package com.deliciasperuanas.backend.dto;

import com.deliciasperuanas.backend.entity.HistorialReclamo;
import java.time.LocalDateTime;

public record HistorialReclamoResponse(Long id,Long reclamoId, LocalDateTime fechaCambio,
        String estadoAnterior,String estadoNuevo,String comentario,String realizadoPor) {
    public static HistorialReclamoResponse from(HistorialReclamo h) {
        return new HistorialReclamoResponse(h.getId(),h.getReclamo().getId(),h.getFechaCambio(),
            h.getEstadoAnterior(),h.getEstadoNuevo(),h.getComentario(),h.getRealizadoPor());
    }
}
