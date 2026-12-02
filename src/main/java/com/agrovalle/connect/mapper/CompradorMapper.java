package com.agrovalle.connect.mapper;

import com.agrovalle.connect.dto.CompradorResponse;
import com.agrovalle.connect.dto.RegistroCompradorRequest;
import com.agrovalle.connect.model.Comprador;
import com.agrovalle.connect.model.Municipio;
import com.agrovalle.connect.model.Rol;
import com.agrovalle.connect.model.Usuario;
import org.springframework.stereotype.Component;

/**
 * Convierte entre la solicitud de registro de comprador, las entidades y la respuesta.
 */
@Component
public class CompradorMapper {

    /**
     * Crea el usuario de acceso del comprador.
     *
     * @param solicitud datos del registro
     * @param correo correo normalizado en minúsculas
     * @param contrasenaHash contraseña ya cifrada
     * @param rol rol COMPRADOR
     * @return el usuario, sin guardar
     */
    public Usuario aUsuario(RegistroCompradorRequest solicitud, String correo, String contrasenaHash, Rol rol) {
        return new Usuario(solicitud.nombre().trim(), correo, contrasenaHash, rol);
    }

    /**
     * Crea el perfil de comprador.
     *
     * @param solicitud datos del registro
     * @param usuario usuario ya guardado
     * @param municipio municipio resuelto del catálogo
     * @return el perfil, sin guardar
     */
    public Comprador aEntidad(RegistroCompradorRequest solicitud, Usuario usuario, Municipio municipio) {
        return new Comprador(usuario, municipio, solicitud.direccionEntrega().trim());
    }

    /**
     * Convierte el perfil en la respuesta pública.
     *
     * @param comprador perfil guardado
     * @return la respuesta
     */
    public CompradorResponse aRespuesta(Comprador comprador) {
        return new CompradorResponse(comprador.getId(), comprador.getNombre(), comprador.getCorreo(),
                comprador.getMunicipio().getNombre(), comprador.getDireccionEntrega());
    }
}
