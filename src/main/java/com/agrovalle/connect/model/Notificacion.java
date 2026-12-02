package com.agrovalle.connect.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Aviso dirigido a un usuario por un pedido o un contacto (tabla {@code notificacion}, HU-12). La genera un
 * observador de los eventos de dominio, sin que el servicio que originó el evento la conozca.
 */
@Entity
@Table(name = "notificacion")
public class Notificacion {

    private static final int LONGITUD_TIPO = 25;
    private static final int LONGITUD_MENSAJE = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "orden_id")
    private Long ordenId;

    @Column(name = "tipo", nullable = false, length = LONGITUD_TIPO)
    private String tipo;

    @Column(name = "mensaje", nullable = false, length = LONGITUD_MENSAJE)
    private String mensaje;

    @Column(name = "leida", nullable = false)
    private boolean leida;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private Instant creadaEn;

    /** Constructor sin argumentos requerido por JPA. */
    protected Notificacion() {
    }

    /**
     * Crea una notificación sin leer.
     *
     * @param usuarioId usuario destinatario
     * @param ordenId orden relacionada, o {@code null} si no aplica
     * @param tipo tipo de notificación
     * @param mensaje texto que verá el destinatario
     * @param creadaEn instante de creación, tomado del reloj de la aplicación
     */
    public Notificacion(Long usuarioId, Long ordenId, TipoNotificacion tipo, String mensaje, Instant creadaEn) {
        this.usuarioId = usuarioId;
        this.ordenId = ordenId;
        this.tipo = tipo.name();
        this.mensaje = mensaje;
        this.leida = false;
        this.creadaEn = creadaEn;
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Long getOrdenId() {
        return ordenId;
    }

    public String getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isLeida() {
        return leida;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }
}
