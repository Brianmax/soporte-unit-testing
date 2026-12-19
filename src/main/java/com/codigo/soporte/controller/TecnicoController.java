package com.codigo.soporte.controller;

import java.util.UUID;

import com.codigo.soporte.dto.TecnicoRequest;
import com.codigo.soporte.dto.TecnicoResponse;
import com.codigo.soporte.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tecnicos")
public class TecnicoController {

    private final TecnicoService tecnicoService;

    public TecnicoController(TecnicoService tecnicoService) {
        this.tecnicoService = tecnicoService;
    }

    @PostMapping
    public ResponseEntity<TecnicoResponse> registrar(@Valid @RequestBody TecnicoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tecnicoService.registrar(request));
    }

    @GetMapping("/{id}")
    public TecnicoResponse buscarPorId(@PathVariable UUID id) {
        return tecnicoService.buscarPorId(id);
    }
}
