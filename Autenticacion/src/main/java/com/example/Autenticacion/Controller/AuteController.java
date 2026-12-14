package com.example.Autenticacion.Controller;

import com.example.Autenticacion.DTO.*;
import com.example.Autenticacion.Model.AuteUsuario;
import com.example.Autenticacion.Service.AuteService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/aute")
public class AuteController {

    @Autowired
    private AuteService service;

    @PostMapping({"/registrar", "/registro"})
    public ResponseEntity<?> registrar(@Valid @RequestBody RegistroRequestDTO dto) {
        AuteUsuario nuevo = service.registrar(dto);
        Map<String, Object> res = Map.of(
                "mensaje", "Usuario registrado correctamente",
                "id", nuevo.getId(),
                "email", nuevo.getEmail(),
                "rol", nuevo.getRol()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO dto) {
        AuthResponseDTO response = service.login(dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/listar")
    @Operation(summary = "Listar cuentas", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<AuteDTO>> listar() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @PostMapping("/admin/usuarios")
    @Operation(summary = "Crear cuenta administrativamente", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<AuteDTO> crearUsuarioAdmin(@Valid @RequestBody CrearUsuarioAdminDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearUsuarioAdmin(dto));
    }

    @DeleteMapping("/admin/usuarios/{id}")
    @Operation(summary = "Eliminar una cuenta", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> eliminarUsuarioAdmin(@PathVariable Integer id, Authentication authentication) {
        service.eliminarUsuarioAdmin(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/actualizar-password")
    @Operation(summary = "Actualizar contraseña propia", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> actualizarPassword(@Valid @RequestBody ActualizarPasswordDTO dto,
                                                Authentication authentication) {
        String emailAutenticado = authentication.getName();
        service.actualizarPassword(emailAutenticado, dto);
        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente"));
    }

    @GetMapping("/validar-token")
    @Operation(summary = "Validar token", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> validarToken(@RequestHeader("Authorization") String authHeader) {
        if (!authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Se requiere un token Bearer válido."));
        }
        String token = authHeader.substring(7);
        AuteDTO datos = service.obtenerDatosToken(token);
        return ResponseEntity.ok(datos);
    }
}