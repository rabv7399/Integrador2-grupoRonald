package com.deliciasperuanas.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

public record ActualizarTicketRequest(
    @Pattern(regexp="Abierto|En Diagnóstico|Resuelto|Cerrado")
    String estado,
    @Pattern(regexp="P[1-4]")
    String prioridad,
    @Min(0) Long asignadoAId,
    @NotBlank @Size(min=5,max=1500)
    String comentario
) {}
