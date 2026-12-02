package com.agrovalle.connect.service;

import com.agrovalle.connect.dto.CompradorResponse;
import com.agrovalle.connect.dto.RegistroCompradorRequest;
import com.agrovalle.connect.exception.MunicipioNoEncontradoException;
import com.agrovalle.connect.exception.RecursoDuplicadoException;
import com.agrovalle.connect.mapper.CompradorMapper;
import com.agrovalle.connect.model.Comprador;
import com.agrovalle.connect.model.Municipio;
import com.agrovalle.connect.model.Rol;
import com.agrovalle.connect.model.Usuario;
import com.agrovalle.connect.repository.CompradorRepository;
import com.agrovalle.connect.repository.MunicipioRepository;
import com.agrovalle.connect.repository.RolRepository;
import com.agrovalle.connect.repository.UsuarioRepository;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio del registro de compradores: quien compra necesita una cuenta con rol COMPRADOR para crear
 * órdenes (HU-08).
 */
@Service
public class CompradorService {

    private static final String ROL_COMPRADOR = "COMPRADOR";

    private final UsuarioRepository usuarioRepository;
    private final CompradorRepository compradorRepository;
    private final MunicipioRepository municipioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final CompradorMapper mapper;

    /**
     * Crea el servicio con sus dependencias, todas inyectadas por constructor.
     *
     * @param usuarioRepository acceso a usuarios
     * @param compradorRepository acceso a compradores
     * @param municipioRepository acceso al catálogo de municipios
     * @param rolRepository acceso a roles
     * @param passwordEncoder cifrador de contraseñas
     * @param mapper conversor entre DTO y entidades
     */
    @Autowired
    public CompradorService(UsuarioRepository usuarioRepository, CompradorRepository compradorRepository,
            MunicipioRepository municipioRepository, RolRepository rolRepository,
            PasswordEncoder passwordEncoder, CompradorMapper mapper) {
        this.usuarioRepository = usuarioRepository;
        this.compradorRepository = compradorRepository;
        this.municipioRepository = municipioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    /**
     * Registra un comprador con su usuario de acceso.
     *
     * @param solicitud datos ya validados por la capa de presentación
     * @return el comprador registrado
     * @throws RecursoDuplicadoException si el correo ya existe
     * @throws MunicipioNoEncontradoException si el municipio no está en el catálogo del Valle
     */
    @Transactional
    public CompradorResponse registrar(RegistroCompradorRequest solicitud) {
        String correo = solicitud.correo().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new RecursoDuplicadoException("El correo ya está registrado");
        }
        Municipio municipio = municipioRepository.findByNombreIgnoreCase(solicitud.ubicacionValle().trim())
                .orElseThrow(() -> new MunicipioNoEncontradoException(
                        "El municipio no pertenece al catálogo del Valle del Cauca"));
        Rol rol = rolRepository.findByNombre(ROL_COMPRADOR)
                .orElseThrow(() -> new IllegalStateException("El rol COMPRADOR no está configurado"));

        String contrasenaHash = passwordEncoder.encode(solicitud.contrasena());
        Usuario usuario = usuarioRepository.save(mapper.aUsuario(solicitud, correo, contrasenaHash, rol));
        Comprador comprador = compradorRepository.save(mapper.aEntidad(solicitud, usuario, municipio));
        return mapper.aRespuesta(comprador);
    }
}
