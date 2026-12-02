package com.agrovalle.connect.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Orden de compra de un comprador a un solo agricultor (tabla {@code orden_compra}, HU-08). Sus productos
 * viven en {@link OrdenItem}. Nace en estado {@link EstadoOrden#PENDIENTE}.
 */
@Entity
@Table(name = "orden_compra")
public class OrdenCompra {

    private static final int LONGITUD_ESTADO = 25;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comprador_id", nullable = false)
    private Comprador comprador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agricultor_id", nullable = false)
    private Agricultor agricultor;

    @Column(name = "estado", nullable = false, length = LONGITUD_ESTADO)
    private String estado;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    /** Constructor sin argumentos requerido por JPA. */
    protected OrdenCompra() {
    }

    /**
     * Crea una orden pendiente.
     *
     * @param comprador comprador que la solicita
     * @param agricultor agricultor al que pertenecen todos los productos de la orden
     * @param creadoEn instante de creación, tomado del reloj de la aplicación
     */
    public OrdenCompra(Comprador comprador, Agricultor agricultor, Instant creadoEn) {
        this.comprador = comprador;
        this.agricultor = agricultor;
        this.estado = EstadoOrden.PENDIENTE.name();
        this.creadoEn = creadoEn;
        this.actualizadoEn = creadoEn;
    }

    public Long getId() {
        return id;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public Agricultor getAgricultor() {
        return agricultor;
    }

    public String getEstado() {
        return estado;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }
}
