package com.example.tiotec_backend.repository;

import com.example.tiotec_backend.model.Perfil;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
    List<Perfil> findByCuentaId(Long cuentaId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Perfil p where p.id = :id")
    Optional<Perfil> bloquear(@Param("id") Long id);
}
