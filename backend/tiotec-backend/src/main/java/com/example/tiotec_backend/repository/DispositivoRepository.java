package com.example.tiotec_backend.repository;

import com.example.tiotec_backend.model.Dispositivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DispositivoRepository
        extends JpaRepository<Dispositivo, Long> {

    List<Dispositivo> findByPerfilId(Long perfilId);
    boolean existsByPerfilId(Long perfilId);
    boolean existsByIdAndPerfilId(Long id, Long perfilId);
    List<Dispositivo> findByPerfilIdIn(List<Long> perfiles);
}