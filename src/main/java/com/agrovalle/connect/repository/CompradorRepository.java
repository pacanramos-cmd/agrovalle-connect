package com.agrovalle.connect.repository;

import com.agrovalle.connect.model.Comprador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a los perfiles de comprador.
 */
@Repository
public interface CompradorRepository extends JpaRepository<Comprador, Long> {
}
