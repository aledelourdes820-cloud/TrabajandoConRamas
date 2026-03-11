package com.maikii.tiendacosmeticos.controller;

import com.maikii.tiendacosmeticos.model.Producto;
import com.maikii.tiendacosmeticos.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/categorias")
    public List<String> categorias() {
        return productoService.getCategoriasValidas();
    }

    @GetMapping
    public List<Producto> listar() {
        return productoService.listar();
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<?> obtenerPorCodigo(@PathVariable String codigo) {
        return productoService.buscarPorCodigo(codigo)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(mensaje("No existe un producto con ese código")));
    }

    @GetMapping("/buscar")
    public List<Producto> buscarPorNombre(@RequestParam("nombre") String nombre) {
        return productoService.buscarPorNombre(nombre);
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Producto producto) {
        try {
            Producto creado = productoService.crear(producto);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(mensaje(e.getMessage()));
        }
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<?> actualizar(@PathVariable String codigo,
                                        @RequestBody Producto datos) {
        try {
            Producto actualizado = productoService.actualizar(codigo, datos);
            return ResponseEntity.ok(actualizado);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensaje(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(mensaje(e.getMessage()));
        }
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<?> eliminar(@PathVariable String codigo) {
        try {
            productoService.eliminar(codigo);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensaje(e.getMessage()));
        }
    }

    @PostMapping("/{codigo}/vender")
    public ResponseEntity<?> vender(@PathVariable String codigo,
                                    @RequestParam("cantidad") int cantidad) {
        try {
            Producto producto = productoService.vender(codigo, cantidad);
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("producto", producto);
            respuesta.put("cantidadVendida", cantidad);
            respuesta.put("total", producto.getPrecio() * cantidad);
            return ResponseEntity.ok(respuesta);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensaje(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(mensaje(e.getMessage()));
        }
    }

    @PostMapping("/{codigo}/reponer")
    public ResponseEntity<?> reponer(@PathVariable String codigo,
                                     @RequestParam("cantidad") int cantidad) {
        try {
            Producto producto = productoService.reponer(codigo, cantidad);
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("producto", producto);
            respuesta.put("cantidadAgregada", cantidad);
            return ResponseEntity.ok(respuesta);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensaje(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(mensaje(e.getMessage()));
        }
    }

    // Manejo sencillo de errores de validación
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> manejarValidaciones(MethodArgumentNotValidException ex) {
        Map<String, Object> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage())
        );
        return errores;
    }

    private Map<String, String> mensaje(String msg) {
        Map<String, String> m = new HashMap<>();
        m.put("mensaje", msg);
        return m;
    }
}

