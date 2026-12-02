package com.agrovalle.connect.repository;

import com.agrovalle.connect.model.OrdenItem;
import com.agrovalle.connect.model.OrdenItemId;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Acceso a las líneas de orden y a los precios de las transacciones (HU-03).
 */
@Repository
public interface OrdenItemRepository extends JpaRepository<OrdenItem, OrdenItemId> {

    /**
     * Precios unitarios de las transacciones de un tipo de producto registradas desde un instante, sin contar
     * las órdenes en el estado excluido.
     *
     * @param tipo nombre del tipo de producto, sin importar mayúsculas
     * @param desde inicio de la ventana de tiempo
     * @param excluido estado de orden que no se cuenta (canceladas)
     * @return los precios unitarios, en el orden en que los devuelve la base
     */
    @Query("select i.precioUnitario from OrdenItem i "
            + "where lower(i.producto.tipoProducto.nombre) = lower(:tipo) "
            + "and i.orden.creadoEn >= :desde and i.orden.estado <> :excluido")
    List<BigDecimal> preciosDesde(@Param("tipo") String tipo, @Param("desde") Instant desde,
            @Param("excluido") String excluido);
}
