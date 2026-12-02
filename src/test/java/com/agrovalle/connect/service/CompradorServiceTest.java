package com.agrovalle.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Pruebas unitarias del registro de compradores, con los repositorios simulados.
 */
@ExtendWith(MockitoExtension.class)
class CompradorServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CompradorRepository compradorRepository;

    @Mock
    private MunicipioRepository municipioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private CompradorService servicio;

    @BeforeEach
    void crearServicio() {
        servicio = new CompradorService(usuarioRepository, compradorRepository, municipioRepository,
                rolRepository, passwordEncoder, new CompradorMapper());
    }

    private RegistroCompradorRequest solicitud() {
        return new RegistroCompradorRequest("Luis Gomez", "Cali", "Calle 5 # 10-20", "Luis@Correo.com",
                "clave12345");
    }

    @Test
    void registraCompradorConContrasenaCifradaYCorreoEnMinusculas() {
        when(municipioRepository.findByNombreIgnoreCase("Cali")).thenReturn(Optional.of(new Municipio("Cali")));
        when(rolRepository.findByNombre("COMPRADOR")).thenReturn(Optional.of(new Rol("COMPRADOR")));
        when(passwordEncoder.encode("clave12345")).thenReturn("hash-bcrypt");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(llamada -> llamada.getArgument(0));
        when(compradorRepository.save(any(Comprador.class))).thenAnswer(llamada -> llamada.getArgument(0));

        CompradorResponse respuesta = servicio.registrar(solicitud());

        ArgumentCaptor<Usuario> usuario = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuario.capture());
        assertEquals("luis@correo.com", usuario.getValue().getCorreo());
        assertEquals("hash-bcrypt", usuario.getValue().getContrasenaHash());
        assertEquals("COMPRADOR", usuario.getValue().getRol().getNombre());
        assertEquals("Cali", respuesta.ubicacionValle());
        assertEquals("Calle 5 # 10-20", respuesta.direccionEntrega());
        assertEquals("luis@correo.com", respuesta.correo());
    }

    @Test
    void correoDuplicadoLanzaRecursoDuplicado() {
        when(usuarioRepository.existsByCorreo("luis@correo.com")).thenReturn(true);

        assertThrows(RecursoDuplicadoException.class, () -> servicio.registrar(solicitud()));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void municipioFueraDelCatalogoLanzaMunicipioNoEncontrado() {
        when(municipioRepository.findByNombreIgnoreCase("Cali")).thenReturn(Optional.empty());

        assertThrows(MunicipioNoEncontradoException.class, () -> servicio.registrar(solicitud()));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void sinRolCompradorConfiguradoFallaConEstadoIlegal() {
        when(municipioRepository.findByNombreIgnoreCase("Cali")).thenReturn(Optional.of(new Municipio("Cali")));
        when(rolRepository.findByNombre("COMPRADOR")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> servicio.registrar(solicitud()));
    }
}
