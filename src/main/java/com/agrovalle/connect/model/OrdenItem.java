package com.agrovalle.connect.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Línea de una orden (tabla {@code orden_item}): resuelve la relación N:M entre orden y producto. El precio
 * unitario se copia al momento de la compra para conservar el historial que usa HU-03.
 */
@Entity
@Table(name = "orden_item")
public class OrdenItem {

    private static final int PRECISION_CANTIDAD = 10;
    private static final int PRECISION_PRECIO = 12;
    private static final int ESCALA = 2;

    @EmbeddedId
    private OrdenItemId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orden_id", insertable = false, updatable = false)
    private OrdenCompra orden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", insertable = false, updatable = false)
    private Producto producto;

    @Column(name = "cantidad", nullable = false, precision = PRECISION_CANTIDAD, scale = ESCALA)
    private BigDecimal cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = PRECISION_PRECIO, scale = ESCALA)
    private BigDecimal precioUnitario;

    /** Constructor sin argumentos requerido por JPA. */
    protected OrdenItem() {
    }

    /**
     * Crea una línea de orden. La orden debe estar guardada para que tenga identificador.
     *
     * @param orden orden a la que pertenece, ya persistida
     * @param producto producto solicitado
     * @param cantidad cantidad pedida, mayor que cero
     * @param precioUnitario precio por unidad vigente al momento de la compra
     */
    public OrdenItem(OrdenCompra orden, Producto producto, BigDecimal cantidad, BigDecimal precioUnitario) {
        this.id = new OrdenItemId(orden.getId(), producto.getId());
        this.orden = orden;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public OrdenItemId getId() {
        return id;
    }

    public OrdenCompra getOrden() {
        return orden;
    }

    public Producto getProducto() {
        return producto;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    /**
     * Valor de la línea.
     *
     * @return cantidad por precio unitario
     */
    public BigDecimal getSubtotal() {
        return cantidad.multiply(precioUnitario);
    }
}
