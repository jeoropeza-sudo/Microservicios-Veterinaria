package cl.veterinaria.ms_usuarios.controller;

import cl.veterinaria.ms_usuarios.config.UsuarioAutenticado;
import cl.veterinaria.ms_usuarios.dto.ActualizarPerfilDTO;
import cl.veterinaria.ms_usuarios.dto.CrearPerfilDTO;
import cl.veterinaria.ms_usuarios.dto.PerfilUsuarioDTO;
import cl.veterinaria.ms_usuarios.exception.UsuarioException;
import cl.veterinaria.ms_usuarios.service.PerfilUsuarioService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final PerfilUsuarioService service;
    private final String internalSecret;

    public UsuarioController(PerfilUsuarioService service,
                             @Value("${usuarios.internal.secret}") String internalSecret) {
        this.service = service;
        this.internalSecret = internalSecret;
    }

    @PostMapping("/crear-base")
    @Operation(hidden = true)
    @ResponseStatus(HttpStatus.CREATED)
    public PerfilUsuarioDTO crearBase(@Valid @RequestBody CrearPerfilDTO request,
                                      @RequestHeader(value = "X-Usuarios-Token", required = false) String token) {
        if (!coincideSecreto(token)) {
            throw new UsuarioException(HttpStatus.FORBIDDEN, "No tienes permisos para crear perfiles.");
        }
        return service.crearBase(request);
    }

    @GetMapping("/mi-perfil")
    @Operation(summary = "Obtener perfil propio", security = @SecurityRequirement(name = "bearerAuth"))
    public PerfilUsuarioDTO obtenerMiPerfil(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.obtenerMiPerfil(usuario);
    }

    @PutMapping("/mi-perfil")
    @Operation(summary = "Actualizar perfil propio", security = @SecurityRequirement(name = "bearerAuth"))
    public PerfilUsuarioDTO actualizarMiPerfil(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestBody ActualizarPerfilDTO request) {
        return service.actualizarMiPerfil(usuario, request);
    }

    @GetMapping("/admin/todos")
    @Operation(summary = "Listar perfiles", security = @SecurityRequirement(name = "bearerAuth"))
    public List<PerfilUsuarioDTO> listarTodos(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.listarTodos();
    }

    @PutMapping("/admin/{idAuth}")
    @Operation(summary = "Actualizar perfil", security = @SecurityRequirement(name = "bearerAuth"))
    public PerfilUsuarioDTO actualizarPerfilAdmin(
            @PathVariable Integer idAuth,
            @Valid @RequestBody ActualizarPerfilDTO request) {
        return service.actualizarPerfilAdmin(idAuth, request);
    }

    @DeleteMapping("/interno/{idAuth}")
    @Operation(hidden = true)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPerfilInterno(
            @PathVariable Integer idAuth,
            @RequestHeader(value = "X-Usuarios-Token", required = false) String token) {
        if (!coincideSecreto(token)) {
            throw new UsuarioException(HttpStatus.FORBIDDEN, "No tienes permisos para eliminar perfiles.");
        }
        service.eliminarPerfilInterno(idAuth);
    }

    private boolean coincideSecreto(String token) {
        return token != null && MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8),
                internalSecret.getBytes(StandardCharsets.UTF_8));
    }
}
