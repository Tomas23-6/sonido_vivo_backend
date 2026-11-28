package cl.duoc.sonidovivo.service;

import cl.duoc.sonidovivo.dto.LoginRequest;
import cl.duoc.sonidovivo.dto.RegisterRequest;
import cl.duoc.sonidovivo.model.Rol;
import cl.duoc.sonidovivo.model.Usuario;
import cl.duoc.sonidovivo.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Usuario registrar(RegisterRequest req) {
        if (Period.between(req.getFechaNacimiento(), LocalDate.now()).getYears() < 14) {
            throw new IllegalArgumentException("Debes tener al menos 14 años para registrarte.");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(req.getCorreo().trim())) {
            throw new IllegalArgumentException("El correo ya se encuentra registrado.");
        }

        Usuario nuevo = Usuario.builder()
                .nombre(req.getNombre().trim())
                .apellido(req.getApellido().trim())
                .fechaNacimiento(req.getFechaNacimiento())
                .correo(req.getCorreo().trim().toLowerCase())
                .password(req.getPassword())
                .direccion(req.getDireccion().trim())
                .region(req.getRegion().trim())
                .genero(req.getGenero() != null ? req.getGenero() : "Otro")
                .rol(Rol.CLIENTE)
                .activo(true)
                .intentosFallidos(0)
                .bloqueado(false)
                .build();

        return usuarioRepository.save(nuevo);
    }

    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public Usuario login(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(req.getCorreo().trim())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales incorrectas o usuario no registrado."));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalStateException("Esta cuenta se encuentra desactivada. Contacta al administrador.");
        }
        if (Boolean.TRUE.equals(usuario.getBloqueado())) {
            throw new IllegalStateException("Esta cuenta está BLOQUEADA tras 3 intentos fallidos.");
        }

        if (!usuario.getPassword().equals(req.getPassword())) {
            int intentos = usuario.getIntentosFallidos() + 1;
            usuario.setIntentosFallidos(intentos);
            if (intentos >= 3) {
                usuario.setBloqueado(true);
                usuarioRepository.save(usuario);
                throw new IllegalStateException("Has alcanzado el límite de 3 intentos. Tu cuenta fue BLOQUEADA.");
            }
            usuarioRepository.save(usuario);
            throw new IllegalArgumentException("Contraseña incorrecta. Intentos restantes: " + (3 - intentos));
        }

        usuario.setIntentosFallidos(0);
        return usuarioRepository.save(usuario);
    }
}