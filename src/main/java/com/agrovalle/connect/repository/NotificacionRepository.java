package com.agrovalle.connect.repository;

import com.agrovalle.connect.model.Notificacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a las notificaciones de los usuarios.
 */
@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    /**
     * Notificaciones de un usuario, de la más reciente a la más antigua.
     *
     * @param usuarioId usuario destinatario
     * @return la lista, vacía si no tiene notificaciones
     */
    List<Notificacion> findByUsuarioIdOrderByCreadaEnDescIdDesc(Long usuarioId);
}
