package com.agrovalle.connect.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Perfil de comprador (tabla {@code comprador}). Es una relación 1 a 1 con {@link Usuario}: comparte su
 * identificador ({@code usuario_id}) como llave primaria y foránea a la vez, igual que {@link Agricultor}.
 */
@Entity
@Table(name = "comprador")
public class Comprador {

    private static final int LONGITUD_DIRECCION = 200;

    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "municipio_id", nullable = false)
    private Municipio municipio;

    @Column(name = "direccion_entrega", nullable = false, length = LONGITUD_DIRECCION)
    private String direccionEntrega;

    /** Constructor sin argumentos requerido por JPA. */
    protected Comprador() {
    }

    /**
     * Crea el perfil de un comprador.
     *
     * @param usuario usuario ya guardado al que pertenece el perfil
     * @param municipio municipio del Valle del Cauca donde recibe los pedidos
     * @param direccionEntrega destino de las entregas
     */
    public Comprador(Usuario usuario, Municipio municipio, String direccionEntrega) {
        this.usuario = usuario;
        this.municipio = municipio;
        this.direccionEntrega = direccionEntrega;
    }

    /**
     * Identificador del comprador, igual al del usuario asociado.
     *
     * @return la llave primaria compartida
     */
    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNombre() {
        return usuario.getNombre();
    }

    public String getCorreo() {
        return usuario.getCorreo();
    }

    public Municipio getMunicipio() {
        return municipio;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }
}
