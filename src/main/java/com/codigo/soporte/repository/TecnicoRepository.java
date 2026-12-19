package com.codigo.soporte.repository;

import java.util.UUID;

import com.codigo.soporte.entity.TecnicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TecnicoRepository extends JpaRepository<TecnicoEntity, UUID> {

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
