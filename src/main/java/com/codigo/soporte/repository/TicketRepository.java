package com.codigo.soporte.repository;

import java.util.List;
import java.util.UUID;

import com.codigo.soporte.entity.TicketEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<TicketEntity, UUID> {

    @Query("select t from TicketEntity t where t.tecnico.id = :tecnicoId")
    List<TicketEntity> findByTecnicoId(@Param("tecnicoId") UUID tecnicoId);
}
