package com.codigo.soporte.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TecnicoResponse {
    private final UUID id;
    private final String username;
    private final String email;
    private final String nombre;
    private final int ticketsActivos;
}
