package com.deliciasperuanas.backend.dto;

import com.deliciasperuanas.backend.entity.ReclamoCliente;
import java.time.LocalDateTime;

public record ReclamoResponse(Long id,String codigo,String titulo,String motivo,
        String descripcion,String estado,String usuarioReporta,LocalDateTime fechaRegistro) {
    public static ReclamoResponse from(ReclamoCliente r) {
        return new ReclamoResponse(r.getId(),r.getCodigo(),r.getTitulo(),r.getMotivo(),
            r.getDescripcion(),r.getEstado(),r.getUsuarioReporta(),r.getFechaRegistro());
    }
}
