package com.example.tiotec_backend.repository;

import com.example.tiotec_backend.model.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
}