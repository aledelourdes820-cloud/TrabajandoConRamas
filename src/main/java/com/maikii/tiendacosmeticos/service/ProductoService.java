package com.maikii.tiendacosmeticos.service;

import com.maikii.tiendacosmeticos.model.Producto;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ProductoService {

    // Almacenamiento en memoria (Map por código)
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    // Categorías permitidas
    private static final List<String> CATEGORIAS_VALIDAS = Arrays.asList(
            "Maquillaje",
            "Cuidado de la piel",
            "Cuidado del cabello",
            "Fragancias",
            "Accesorios"
    );

    public List<String> getCategoriasValidas() {
        return CATEGORIAS_VALIDAS;
    }

    public boolean esCategoriaValida(String categoria) {
        if (categoria == null) {
            return false;
        }
        return CATEGORIAS_VALIDAS.stream()
                .anyMatch(c -> c.equalsIgnoreCase(categoria.trim()));
    }

    public List<Producto> listar() {
        return new ArrayList<>(productos.values());
    }

    public Optional<Producto> buscarPorCodigo(String codigo) {
        if (codigo == null) return Optional.empty();
        return Optional.ofNullable(productos.get(codigo.trim().toUpperCase()));
    }

    public List<Producto> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String buscado = nombre.trim().toLowerCase();
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : productos.values()) {
            if (p.getNombre() != null &&
                    p.getNombre().toLowerCase().contains(buscado)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public Producto crear(Producto producto) {
        String codigoNormalizado = producto.getCodigo().trim().toUpperCase();
        if (productos.containsKey(codigoNormalizado)) {
            throw new IllegalArgumentException("Ya existe un producto con ese código");
        }
        if (!esCategoriaValida(producto.getCategoria())) {
            throw new IllegalArgumentException("Categoría inválida");
        }
        producto.setCodigo(codigoNormalizado);
        productos.put(codigoNormalizado, producto);
        return producto;
    }

    public Producto actualizar(String codigo, Producto datos) {
        String codigoNormalizado = codigo.trim().toUpperCase();
        Producto existente = productos.get(codigoNormalizado);
        if (existente == null) {
            throw new NoSuchElementException("No existe un producto con ese código");
        }
        if (datos.getNombre() != null && !datos.getNombre().trim().isEmpty()) {
            existente.setNombre(datos.getNombre());
        }
        if (datos.getCategoria() != null && !datos.getCategoria().trim().isEmpty()) {
            if (!esCategoriaValida(datos.getCategoria())) {
                throw new IllegalArgumentException("Categoría inválida");
            }
            existente.setCategoria(datos.getCategoria());
        }
        if (datos.getPrecio() != null && datos.getPrecio() > 0) {
            existente.setPrecio(datos.getPrecio());
        }
        if (datos.getStock() != null && datos.getStock() >= 0) {
            existente.setStock(datos.getStock());
        }
        return existente;
    }

    public void eliminar(String codigo) {
        String codigoNormalizado = codigo.trim().toUpperCase();
        if (productos.remove(codigoNormalizado) == null) {
            throw new NoSuchElementException("No existe un producto con ese código");
        }
    }

    public Producto vender(String codigo, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0");
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        Producto p = productos.get(codigoNormalizado);
        if (p == null) {
            throw new NoSuchElementException("No existe un producto con ese código");
        }
        if (p.getStock() < cantidad) {
            throw new IllegalArgumentException("No hay suficiente stock. Stock actual: " + p.getStock());
        }
        p.setStock(p.getStock() - cantidad);
        return p;
    }

    public Producto reponer(String codigo, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0");
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        Producto p = productos.get(codigoNormalizado);
        if (p == null) {
            throw new NoSuchElementException("No existe un producto con ese código");
        }
        p.setStock(p.getStock() + cantidad);
        return p;
    }
}

