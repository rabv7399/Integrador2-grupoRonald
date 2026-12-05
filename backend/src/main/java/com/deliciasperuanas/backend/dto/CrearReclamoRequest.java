package com.deliciasperuanas.backend.dto;

import jakarta.validation.constraints.*;

public record CrearReclamoRequest(
    @NotBlank @Size(min=5,max=150) String titulo,
    @NotBlank @Pattern(regexp="ATENCION|PEDIDO|ENTREGA|RESERVA|COBRO|OTRO")
        String motivo,
    @NotBlank @Size(min=10,max=2000) String descripcion
) {}
