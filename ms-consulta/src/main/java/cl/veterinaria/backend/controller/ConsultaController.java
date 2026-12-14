package cl.veterinaria.backend.controller;

import cl.veterinaria.backend.dto.ResponderConsultaRequest;
import cl.veterinaria.backend.config.UsuarioAutenticado;
import cl.veterinaria.backend.model.Consulta;
import cl.veterinaria.backend.service.ConsultaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultas")
@Tag(name = "Consultas", description = "Endpoints para gestionar mensajes de contacto de clientes")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las consultas", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<Consulta>> listarConsultas() {
        return ResponseEntity.ok(consultaService.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener consulta por ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Consulta> obtenerConsulta(@PathVariable Long id) {
        return consultaService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mis-consultas")
    @Operation(summary = "Listar consultas del usuario autenticado",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<Consulta>> listarMisConsultas(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(consultaService.listarPorCorreo(usuario.email()));
    }

    @PostMapping
    @Operation(summary = "Crear una nueva consulta")
    public ResponseEntity<Consulta> crearConsulta(@Valid @RequestBody Consulta consulta) {
        return ResponseEntity.status(HttpStatus.CREATED).body(consultaService.guardar(consulta));
    }

    @PutMapping("/{id}/responder")
    @Operation(summary = "Responder una consulta", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Consulta> responder(
            @PathVariable Long id,
            @Valid @RequestBody ResponderConsultaRequest request) {
        return consultaService.responder(id, request.respuesta())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/marcar-leida")
    @Operation(summary = "Marcar consulta como leída", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Consulta> marcarComoLeida(@PathVariable Long id) {
        return consultaService.marcarComoLeida(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una consulta", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> eliminarConsulta(@PathVariable Long id) {
        if (consultaService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}