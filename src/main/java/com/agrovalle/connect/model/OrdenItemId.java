package com.agrovalle.connect.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Llave primaria compuesta de {@link OrdenItem}: orden y producto (tabla {@code orden_item}).
 */
@Embeddable
public class OrdenItemId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "orden_id", nullable = false)
    private Long ordenId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    /** Constructor sin argumentos requerido por JPA. */
    protected OrdenItemId() {
    }

    /**
     * Crea la llave compuesta.
     *
     * @param ordenId identificador de la orden
     * @param productoId identificador del producto
     */
    public OrdenItemId(Long ordenId, Long productoId) {
        this.ordenId = ordenId;
        this.productoId = productoId;
    }

    public Long getOrdenId() {
        return ordenId;
    }

    public Long getProductoId() {
        return productoId;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof OrdenItemId)) {
            return false;
        }
        OrdenItemId que = (OrdenItemId) otro;
        return Objects.equals(ordenId, que.ordenId) && Objects.equals(productoId, que.productoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ordenId, productoId);
    }
}
