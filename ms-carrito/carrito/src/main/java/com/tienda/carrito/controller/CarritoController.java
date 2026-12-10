package com.tienda.carrito.controller;

import com.tienda.carrito.dto.AgregarItemRequest;
import com.tienda.carrito.config.UsuarioAutenticado;
import com.tienda.carrito.model.Carrito;
import com.tienda.carrito.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carrito")
@RequiredArgsConstructor
@Tag(name = "Carrito de Compras", description = "Gestión temporal de productos y servicios antes de finalizar la compra")
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping("/{usuarioId}")
    @Operation(summary = "Obtener carrito", description = "Devuelve el carrito del usuario autenticado", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Carrito> obtenerCarrito(@PathVariable Long usuarioId,
                                                  @AuthenticationPrincipal UsuarioAutenticado usuario) {
        validarPropietario(usuarioId, usuario);
        return ResponseEntity.ok(carritoService.obtenerCarritoPorUsuario(usuarioId));
    }

    @PostMapping("/{usuarioId}/items")
    @Operation(summary = "Agregar artículo", description = "Agrega un artículo al carrito del usuario autenticado", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Carrito> agregarItem(
            @PathVariable Long usuarioId,
            @RequestBody AgregarItemRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        validarPropietario(usuarioId, usuario);
        Carrito actualizado = carritoService.agregarProducto(usuarioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(actualizado);
    }

    @PutMapping("/{usuarioId}/items/{tipo}/{codigo}")
    @Operation(summary = "Actualizar cantidad", description = "Modifica la cantidad de un artículo del carrito propio", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Carrito> actualizarCantidad(
            @PathVariable Long usuarioId,
            @PathVariable String tipo,
            @PathVariable String codigo,
            @RequestParam Integer cantidad,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        validarPropietario(usuarioId, usuario);
        return ResponseEntity.ok(carritoService.actualizarCantidad(usuarioId, tipo, codigo, cantidad));
    }

    @DeleteMapping("/{usuarioId}/items/{tipo}/{codigo}")
    @Operation(summary = "Eliminar artículo", description = "Quita un artículo del carrito propio", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Carrito> eliminarItem(
            @PathVariable Long usuarioId,
            @PathVariable String tipo,
            @PathVariable String codigo,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        validarPropietario(usuarioId, usuario);
        return ResponseEntity.ok(carritoService.eliminarProducto(usuarioId, tipo, codigo));
    }

    @DeleteMapping("/{usuarioId}")
    @Operation(summary = "Vaciar carrito", description = "Elimina los artículos del carrito propio", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> vaciarCarrito(@PathVariable Long usuarioId,
                                              @AuthenticationPrincipal UsuarioAutenticado usuario) {
        validarPropietario(usuarioId, usuario);
        carritoService.vaciarCarrito(usuarioId);
        return ResponseEntity.noContent().build();
    }

    private void validarPropietario(Long usuarioId, UsuarioAutenticado usuario) {
        boolean administrador = usuario.rol().equalsIgnoreCase("ADMIN")
                || usuario.rol().equalsIgnoreCase("ROLE_ADMIN")
                || usuario.rol().equalsIgnoreCase("ADMINISTRADOR");
        if (!administrador && usuarioId != usuario.id()) {
            throw new AccessDeniedException("Solo puedes acceder a tu propio carrito.");
        }
    }
}