import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Producto {
    private String codigo;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;

    public Producto(String codigo, String nombre, String categoria, double precio, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public String toString() {
        return "Código: " + codigo +
                " | Nombre: " + nombre +
                " | Categoría: " + categoria +
                " | Precio: $" + String.format("%.2f", precio) +
                " | Stock: " + stock;
    }
}

class Inventario {
    private List<Producto> productos = new ArrayList<>();

    // Categorías permitidas para la tienda de cosméticos
    private static final String[] CATEGORIAS_VALIDAS = {
            "Maquillaje",
            "Cuidado de la piel",
            "Cuidado del cabello",
            "Fragancias",
            "Accesorios"
    };

    public static boolean esCategoriaValida(String categoria) {
        for (String c : CATEGORIAS_VALIDAS) {
            if (c.equalsIgnoreCase(categoria.trim())) {
                return true;
            }
        }
        return false;
    }

    public static void mostrarCategoriasValidas() {
        System.out.println("Categorías válidas:");
        for (String c : CATEGORIAS_VALIDAS) {
            System.out.println("- " + c);
        }
    }

    public boolean agregarProducto(Producto producto) {
        if (buscarPorCodigo(producto.getCodigo()) != null) {
            return false; // código repetido
        }
        productos.add(producto);
        return true;
    }

    public Producto buscarPorCodigo(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return p;
            }
        }
        return null;
    }

    public List<Producto> buscarPorNombre(String nombre) {
        List<Producto> resultado = new ArrayList<>();
        String nombreBuscado = nombre.trim().toLowerCase();
        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(nombreBuscado)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public boolean eliminarProducto(String codigo) {
        Producto p = buscarPorCodigo(codigo);
        if (p != null) {
            productos.remove(p);
            return true;
        }
        return false;
    }

    public boolean venderProducto(String codigo, int cantidad) {
        Producto p = buscarPorCodigo(codigo);
        if (p == null) {
            return false;
        }
        if (cantidad <= 0) {
            return false;
        }
        if (p.getStock() < cantidad) {
            return false;
        }
        p.setStock(p.getStock() - cantidad);
        return true;
    }

    public boolean reponerStock(String codigo, int cantidad) {
        Producto p = buscarPorCodigo(codigo);
        if (p == null || cantidad <= 0) {
            return false;
        }
        p.setStock(p.getStock() + cantidad);
        return true;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void listarProductos() {
        if (productos.isEmpty()) {
            System.out.println("No hay productos en el inventario.");
            return;
        }
        System.out.println("==== LISTA DE PRODUCTOS ====");
        for (Producto p : productos) {
            System.out.println(p);
        }
    }
}

public class TiendaCosmeticos {

    private static Scanner scanner = new Scanner(System.in);
    private static Inventario inventario = new Inventario();

    public static void main(String[] args) {
        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Elige una opción: ");

            switch (opcion) {
                case 1:
                    registrarProducto();
                    break;
                case 2:
                    listarProductos();
                    break;
                case 3:
                    buscarProducto();
                    break;
                case 4:
                    actualizarProducto();
                    break;
                case 5:
                    eliminarProducto();
                    break;
                case 6:
                    venderProducto();
                    break;
                case 7:
                    reponerStock();
                    break;
                case 0:
                    System.out.println("Saliendo del sistema. ¡Gracias por usar la tienda de cosméticos!");
                    break;
                default:
                    System.out.println("Opción inválida. Intenta de nuevo.");
            }

            System.out.println();
        } while (opcion != 0);
    }
    