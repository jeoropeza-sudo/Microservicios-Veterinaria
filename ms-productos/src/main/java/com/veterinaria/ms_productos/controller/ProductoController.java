package com.veterinaria.ms_productos.controller;

import com.veterinaria.ms_productos.model.Producto;
import com.veterinaria.ms_productos.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Value("${productos.internal.secret}")
    private String internalSecret;

    @GetMapping
    public List<Producto> listarProductos() {
        return productoService.listarTodos();
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<Producto> obtenerProducto(@PathVariable String codigo) {
        return productoService.buscarPorCodigo(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear producto", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> crearProducto(@Valid @RequestBody Producto producto) {
        if (productoService.existePorCodigo(producto.getCodigo())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Ya existe un producto con el código: " + producto.getCodigo());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.guardar(producto));
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Actualizar producto", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Producto> actualizarProducto(@PathVariable String codigo, @Valid @RequestBody Producto datos) {
        return productoService.actualizar(codigo, datos)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @RequestMapping(value = "/{codigo}/descontar-stock", method = {RequestMethod.PATCH, RequestMethod.PUT})
    @Operation(hidden = true)
    public ResponseEntity<?> descontarStock(@PathVariable String codigo, @RequestParam int cantidad,
                                            @RequestHeader(value = "X-Productos-Token", required = false) String token,
                                            Authentication authentication) {
        if (!autorizadoParaStock(authentication, token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Se requiere autorización de administrador o servicio interno.");
        }
        if (cantidad <= 0) {
            return ResponseEntity.badRequest().body("La cantidad debe ser mayor que cero.");
        }
        Optional<Producto> existente = productoService.buscarPorCodigo(codigo);
        if (existente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Optional<Producto> actualizado = productoService.descontarStock(codigo, cantidad);
        if (actualizado.isEmpty()) {
            return ResponseEntity.badRequest().body("Stock insuficiente para " + existente.get().getNombre());
        }
        return ResponseEntity.ok(actualizado.get());
    }

    @RequestMapping(value = "/{codigo}/reponer-stock", method = {RequestMethod.PATCH, RequestMethod.PUT})
    @Operation(hidden = true)
    public ResponseEntity<?> reponerStock(@PathVariable String codigo, @RequestParam int cantidad,
                                          @RequestHeader(value = "X-Productos-Token", required = false) String token,
                                          Authentication authentication) {
        if (!autorizadoParaStock(authentication, token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Se requiere autorización de administrador o servicio interno.");
        }
        if (cantidad <= 0) {
            return ResponseEntity.badRequest().body("La cantidad debe ser mayor que cero.");
        }
        return productoService.reponerStock(codigo, cantidad)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{codigo}")
    @Operation(summary = "Eliminar producto", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> eliminarProducto(@PathVariable String codigo) {
        if (!productoService.eliminar(codigo)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    private boolean autorizadoParaStock(Authentication authentication, String token) {
        boolean administrador = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        boolean llamadaInterna = token != null && MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8), internalSecret.getBytes(StandardCharsets.UTF_8));
        return administrador || llamadaInterna;
    }
}