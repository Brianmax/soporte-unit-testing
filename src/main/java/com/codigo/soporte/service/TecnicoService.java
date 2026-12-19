package com.codigo.soporte.service;

import java.util.Locale;
import java.util.UUID;

import com.codigo.soporte.dto.TecnicoRequest;
import com.codigo.soporte.dto.TecnicoResponse;
import com.codigo.soporte.entity.TecnicoEntity;
import com.codigo.soporte.exception.RecursoDuplicadoException;
import com.codigo.soporte.exception.RecursoNoEncontradoException;
import com.codigo.soporte.repository.TecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TecnicoService {

    private final TecnicoRepository tecnicoRepository;

    public TecnicoService(TecnicoRepository tecnicoRepository) {
        this.tecnicoRepository = tecnicoRepository;
    }

    @Transactional
    public TecnicoResponse registrar(TecnicoRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (tecnicoRepository.existsByUsername(username)) {
            throw new RecursoDuplicadoException("El username ya existe");
        }
        if (tecnicoRepository.existsByEmail(email)) {
            throw new RecursoDuplicadoException("El email ya existe");
        }

        TecnicoEntity tecnico = new TecnicoEntity();
        tecnico.setUsername(username);
        tecnico.setEmail(email);
        tecnico.setNombre(request.getNombre().trim());
        tecnico.setTicketsActivos(0);

        return toResponse(tecnicoRepository.save(tecnico));
    }

    public TecnicoResponse buscarPorId(UUID id) {
        TecnicoEntity tecnico = tecnicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El tecnico no existe"));
        return toResponse(tecnico);
    }

    private TecnicoResponse toResponse(TecnicoEntity tecnico) {
        return new TecnicoResponse(
                tecnico.getId(),
                tecnico.getUsername(),
                tecnico.getEmail(),
                tecnico.getNombre(),
                tecnico.getTicketsActivos()
        );
    }
}
