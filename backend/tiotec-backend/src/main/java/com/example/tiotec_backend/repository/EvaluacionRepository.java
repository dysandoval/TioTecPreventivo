package com.example.tiotec_backend.repository;

import com.example.tiotec_backend.model.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvaluacionRepository
        extends JpaRepository<Evaluacion, Long> {

    List<Evaluacion> findByPerfilId(Long perfilId);

    List<Evaluacion> findByDispositivoId(Long dispositivoId);
    boolean existsByPerfilId(Long perfilId);
    boolean existsByDispositivoId(Long dispositivoId);
    List<Evaluacion> findByPerfilIdIn(List<Long> perfiles);
}