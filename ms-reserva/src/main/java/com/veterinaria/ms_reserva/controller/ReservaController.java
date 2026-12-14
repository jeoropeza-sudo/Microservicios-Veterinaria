package com.veterinaria.ms_reserva.controller;

import com.veterinaria.ms_reserva.config.UsuarioAutenticado;
import com.veterinaria.ms_reserva.dto.ResponderReservaRequest;
import com.veterinaria.ms_reserva.model.Reserva;
import com.veterinaria.ms_reserva.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las reservas", security = @SecurityRequirement(name = "bearerAuth"))
    public List<Reserva> listarTodas() {
        return reservaService.listarTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una reserva propia o administrada", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Reserva> obtenerPorId(@PathVariable Long id,
                                                 @AuthenticationPrincipal UsuarioAutenticado usuario,
                                                 Authentication authentication) {
        return reservaService.obtenerPorId(id)
                .filter(reserva -> esAdministrador(authentication)
                        || reserva.getEmailCliente().equalsIgnoreCase(usuario.email()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{email}")
    @Operation(summary = "Listar reservas del cliente autenticado", security = @SecurityRequirement(name = "bearerAuth"))
    public List<Reserva> listarPorCliente(@PathVariable String email,
                                          @AuthenticationPrincipal UsuarioAutenticado usuario,
                                          Authentication authentication) {
        if (!esAdministrador(authentication) && !email.equalsIgnoreCase(usuario.email())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes consultar tus propias reservas.");
        }
        return reservaService.listarPorEmail(esAdministrador(authentication) ? email : usuario.email());
    }

    @PostMapping
    @Operation(summary = "Crear una reserva propia", security = @SecurityRequirement(name = "bearerAuth"))
    public Reserva crearReserva(@RequestBody Reserva reserva,
                                @AuthenticationPrincipal UsuarioAutenticado usuario) {
        reserva.setEmailCliente(usuario.email());
        reserva.setEstado("PENDIENTE");
        return reservaService.crearReserva(reserva);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de una reserva propia", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Reserva> actualizarReserva(@PathVariable Long id, @RequestBody Reserva reserva,
                                                      @AuthenticationPrincipal UsuarioAutenticado usuario,
                                                      Authentication authentication) {
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Debes iniciar sesión para actualizar una reserva.");
        }
        return ResponseEntity.ok(reservaService.actualizarReserva(
                id, reserva, usuario.email(), esAdministrador(authentication)));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado de una reserva", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Reserva> cambiarEstado(@PathVariable Long id, @RequestParam String estado) {
        return ResponseEntity.ok(reservaService.cambiarEstado(id, estado));
    }

    @PutMapping("/{id}/responder")
    @Operation(summary = "Responder una reserva", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Reserva> responder(@PathVariable Long id,
                                              @Valid @RequestBody ResponderReservaRequest request,
                                              @AuthenticationPrincipal UsuarioAutenticado usuario) {
        if (usuario == null || !usuario.rol().equalsIgnoreCase("ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo un administrador puede responder reservas.");
        }
        return ResponseEntity.ok(reservaService.responder(id, request.respuesta()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una reserva", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> eliminarReserva(@PathVariable Long id) {
        reservaService.eliminarReserva(id);
        return ResponseEntity.noContent().build();
    }

    private boolean esAdministrador(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}