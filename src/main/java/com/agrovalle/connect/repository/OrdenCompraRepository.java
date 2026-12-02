package com.agrovalle.connect.repository;

import com.agrovalle.connect.model.OrdenCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a las órdenes de compra.
 */
@Repository
public interface OrdenCompraRepository extends JpaRepository<OrdenCompra, Long> {
}
