package com.codigo.soporte.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TicketResponse {
    private final UUID id;
    private final String titulo;
    private final String descripcion;
    private final LocalDate fechaCreacion;
    private final LocalDate fechaLimite;
    private final boolean resuelto;
    private final UUID tecnicoId;
}
