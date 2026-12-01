package com.deliciasperuanas.backend.dto;

import com.deliciasperuanas.backend.entity.AsignadoA;

public record ResponsableResponse(Long id, String nombre, Integer nivel, String especialidad) {
    public static ResponsableResponse from(AsignadoA a) {
        return new ResponsableResponse(a.getId(),a.getNombreResponsable(),a.getNivelSoporte(),a.getEspecialidad());
    }
}
