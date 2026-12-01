package com.deliciasperuanas.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarTicketRequest(
    @NotBlank String estado,
    @NotNull Long responsableId,
    @NotBlank @Size(max=3000) String observacion
) {}
