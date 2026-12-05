package com.deliciasperuanas.backend.dto;

import jakarta.validation.constraints.*;

public record ActualizarReclamoRequest(
    @NotBlank @Pattern(regexp="Pendiente|En atención|Resuelto|Cerrado") String estado,
    @NotBlank @Size(min=5,max=1500) String comentario
) {}
