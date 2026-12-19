package com.codigo.soporte.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.codigo.soporte.dto.TicketRequest;
import com.codigo.soporte.dto.TicketResponse;
import com.codigo.soporte.entity.TecnicoEntity;
import com.codigo.soporte.entity.TicketEntity;
import com.codigo.soporte.exception.RecursoNoEncontradoException;
import com.codigo.soporte.exception.ReglaNegocioException;
import com.codigo.soporte.repository.TecnicoRepository;
import com.codigo.soporte.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TecnicoRepository tecnicoRepository;
    private final Clock clock;

    public TicketService(TicketRepository ticketRepository,
                         TecnicoRepository tecnicoRepository,
                         Clock clock) {
        this.ticketRepository = ticketRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.clock = clock;
    }

    @Transactional
    public TicketResponse crear(TicketRequest request) {
        String titulo = validarTitulo(request.getTitulo());
        LocalDate hoy = LocalDate.now(clock);
        if (request.getFechaLimite().isBefore(hoy)) {
            throw new ReglaNegocioException("La fecha limite no puede ser anterior a hoy");
        }

        TecnicoEntity tecnico = tecnicoRepository.findById(request.getTecnicoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("El tecnico no existe"));
        if (tecnico.getTicketsActivos() >= 5) {
            throw new ReglaNegocioException("El tecnico ya tiene cinco tickets activos");
        }

        TicketEntity ticket = new TicketEntity();
        ticket.setTitulo(titulo);
        ticket.setDescripcion(request.getDescripcion().trim());
        ticket.setFechaCreacion(hoy);
        ticket.setFechaLimite(request.getFechaLimite());
        ticket.setResuelto(false);
        ticket.setTecnico(tecnico);

        tecnico.setTicketsActivos(tecnico.getTicketsActivos() + 1);
        TicketEntity guardado = ticketRepository.save(ticket);
        tecnicoRepository.save(tecnico);
        return toResponse(guardado);
    }

    @Transactional
    public TicketResponse resolver(UUID id) {
        TicketEntity ticket = buscarEntidad(id);
        if (ticket.isResuelto()) {
            throw new ReglaNegocioException("El ticket ya esta resuelto");
        }
        TecnicoEntity tecnico = ticket.getTecnico();
        if (tecnico.getTicketsActivos() <= 0) {
            throw new ReglaNegocioException("El contador de tickets activos es inconsistente");
        }

        ticket.setResuelto(true);
        tecnico.setTicketsActivos(tecnico.getTicketsActivos() - 1);
        TicketEntity guardado = ticketRepository.save(ticket);
        tecnicoRepository.save(tecnico);
        return toResponse(guardado);
    }

    @Transactional
    public TicketResponse cambiarTitulo(UUID id, String nuevoTitulo) {
        String titulo = validarTitulo(nuevoTitulo);
        TicketEntity ticket = buscarEntidad(id);
        if (ticket.isResuelto()) {
            throw new ReglaNegocioException("No se puede editar un ticket resuelto");
        }

        ticket.setTitulo(titulo);
        return toResponse(ticketRepository.save(ticket));
    }

    public List<TicketResponse> listar() {
        return toResponses(ticketRepository.findAll());
    }

    public List<TicketResponse> listarPorTecnico(UUID tecnicoId) {
        if (!tecnicoRepository.existsById(tecnicoId)) {
            throw new RecursoNoEncontradoException("El tecnico no existe");
        }
        return toResponses(ticketRepository.findByTecnicoId(tecnicoId));
    }

    private TicketEntity buscarEntidad(UUID id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El ticket no existe"));
    }

    private String validarTitulo(String valor) {
        String titulo = valor.trim();
        if (!titulo.matches("^[\\p{L}0-9 ]+$")) {
            throw new ReglaNegocioException("El titulo solo admite letras, numeros y espacios");
        }
        return titulo;
    }

    private List<TicketResponse> toResponses(List<TicketEntity> tickets) {
        List<TicketResponse> responses = new ArrayList<>();
        for (TicketEntity ticket : tickets) {
            responses.add(toResponse(ticket));
        }
        return responses;
    }

    private TicketResponse toResponse(TicketEntity ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitulo(),
                ticket.getDescripcion(),
                ticket.getFechaCreacion(),
                ticket.getFechaLimite(),
                ticket.isResuelto(),
                ticket.getTecnico().getId()
        );
    }
}
