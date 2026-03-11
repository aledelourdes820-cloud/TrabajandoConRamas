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

    private static void mostrarMenu() {
        System.out.println("===== TIENDA DE COSMÉTICOS - INVENTARIO =====");
        System.out.println("1. Registrar producto");
        System.out.println("2. Listar productos");
        System.out.println("3. Buscar producto");
        System.out.println("4. Actualizar producto");
        System.out.println("5. Eliminar producto");
        System.out.println("6. Registrar venta");
        System.out.println("7. Reponer stock");
        System.out.println("0. Salir");
    }

    // ---------- Registro de producto con VALIDACIONES ----------
    private static void registrarProducto() {
        System.out.println("=== REGISTRAR PRODUCTO ===");

        String codigo;
        do {
            codigo = leerTexto("Código (no vacío, único): ");
            if (codigo.isEmpty()) {
                System.out.println("El código no puede estar vacío.");
                continue;
            }
            if (inventario.buscarPorCodigo(codigo) != null) {
                System.out.println("Ya existe un producto con ese código. Intenta con otro.");
                codigo = "";
            }
        } while (codigo.isEmpty());

        String nombre;
        do {
            nombre = leerTexto("Nombre del producto: ");
            if (nombre.isEmpty()) {
                System.out.println("El nombre no puede estar vacío.");
            }
        } while (nombre.isEmpty());

        String categoria;
        do {
            Inventario.mostrarCategoriasValidas();
            categoria = leerTexto("Categoría (elige una de las anteriores): ");
            if (!Inventario.esCategoriaValida(categoria)) {
                System.out.println("Categoría inválida. Intenta de nuevo.");
                categoria = "";
            }
        } while (categoria.isEmpty());

        double precio;
        do {
            precio = leerDouble("Precio (mayor que 0): ");
            if (precio <= 0) {
                System.out.println("El precio debe ser mayor que 0.");
            }
        } while (precio <= 0);

        int stock;
        do {
            stock = leerEntero("Stock inicial (0 o más): ");
            if (stock < 0) {
                System.out.println("El stock no puede ser negativo.");
            }
        } while (stock < 0);

        Producto nuevo = new Producto(codigo, nombre, categoria, precio, stock);
        boolean agregado = inventario.agregarProducto(nuevo);

        if (agregado) {
            System.out.println("Producto registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el producto (posible código duplicado).");
        }
    }

    private static void listarProductos() {
        inventario.listarProductos();
    }

    private static void buscarProducto() {
        System.out.println("=== BUSCAR PRODUCTO ===");
        System.out.println("1. Buscar por código");
        System.out.println("2. Buscar por nombre");
        int opcion = leerEntero("Elige una opción: ");

        if (opcion == 1) {
            String codigo = leerTexto("Ingresa el código: ");
            Producto p = inventario.buscarPorCodigo(codigo);
            if (p != null) {
                System.out.println("Producto encontrado:");
                System.out.println(p);
            } else {
                System.out.println("No se encontró un producto con ese código.");
            }
        } else if (opcion == 2) {
            String nombre = leerTexto("Ingresa parte del nombre: ");
            List<Producto> encontrados = inventario.buscarPorNombre(nombre);
            if (encontrados.isEmpty()) {
                System.out.println("No se encontraron productos con ese nombre.");
            } else {
                System.out.println("Productos encontrados:");
                for (Producto p : encontrados) {
                    System.out.println(p);
                }
            }
        } else {
            System.out.println("Opción inválida.");
        }
    }

    private static void actualizarProducto() {
        System.out.println("=== ACTUALIZAR PRODUCTO ===");
        String codigo = leerTexto("Código del producto a actualizar: ");
        Producto p = inventario.buscarPorCodigo(codigo);

        if (p == null) {
            System.out.println("No existe un producto con ese código.");
            return;
        }

        System.out.println("Producto actual:");
        System.out.println(p);

        String nuevoNombre = leerTextoOpcional("Nuevo nombre (enter para mantener el actual): ");
        if (!nuevoNombre.isEmpty()) {
            p.setNombre(nuevoNombre);
        }

        String nuevaCategoria = leerTextoOpcional("Nueva categoría (enter para mantener la actual): ");
        if (!nuevaCategoria.isEmpty()) {
            if (Inventario.esCategoriaValida(nuevaCategoria)) {
                p.setCategoria(nuevaCategoria);
            } else {
                System.out.println("Categoría inválida. Se mantiene la anterior.");
            }
        }

        String precioTexto = leerTextoOpcional("Nuevo precio (enter para mantener el actual): ");
        if (!precioTexto.isEmpty()) {
            try {
                double nuevoPrecio = Double.parseDouble(precioTexto);
                if (nuevoPrecio > 0) {
                    p.setPrecio(nuevoPrecio);
                } else {
                    System.out.println("Precio inválido. Se mantiene el anterior.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Formato de precio inválido. Se mantiene el anterior.");
            }
        }

        String stockTexto = leerTextoOpcional("Nuevo stock (enter para mantener el actual): ");
        if (!stockTexto.isEmpty()) {
            try {
                int nuevoStock = Integer.parseInt(stockTexto);
                if (nuevoStock >= 0) {
                    p.setStock(nuevoStock);
                } else {
                    System.out.println("Stock inválido. Se mantiene el anterior.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Formato de stock inválido. Se mantiene el anterior.");
            }
        }

        System.out.println("Producto actualizado:");
        System.out.println(p);
    }

    private static void eliminarProducto() {
        System.out.println("=== ELIMINAR PRODUCTO ===");
        String codigo = leerTexto("Código del producto a eliminar: ");
        boolean eliminado = inventario.eliminarProducto(codigo);
        if (eliminado) {
            System.out.println("Producto eliminado correctamente.");
        } else {
            System.out.println("No existe un producto con ese código.");
        }
    }

    private static void venderProducto() {
        System.out.println("=== REGISTRAR VENTA ===");
        String codigo = leerTexto("Código del producto: ");
        Producto p = inventario.buscarPorCodigo(codigo);

        if (p == null) {
            System.out.println("No existe un producto con ese código.");
            return;
        }

        System.out.println("Producto:");
        System.out.println(p);

        int cantidad = leerEntero("Cantidad a vender: ");
        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que 0.");
            return;
        }

        if (p.getStock() < cantidad) {
            System.out.println("No hay suficiente stock. Stock actual: " + p.getStock());
            return;
        }

        boolean ok = inventario.venderProducto(codigo, cantidad);
        if (ok) {
            double total = p.getPrecio() * cantidad;
            System.out.println("Venta registrada correctamente.");
            System.out.println("Total a pagar: $" + String.format("%.2f", total));
            System.out.println("Stock restante: " + p.getStock());
        } else {
            System.out.println("No se pudo registrar la venta.");
        }
    }

    private static void reponerStock() {
        System.out.println("=== REPONER STOCK ===");
        String codigo = leerTexto("Código del producto: ");
        Producto p = inventario.buscarPorCodigo(codigo);

        if (p == null) {
            System.out.println("No existe un producto con ese código.");
            return;
        }

        System.out.println("Producto:");
        System.out.println(p);

        int cantidad = leerEntero("Cantidad a agregar al stock: ");
        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que 0.");
            return;
        }

        boolean ok = inventario.reponerStock(codigo, cantidad);
        if (ok) {
            System.out.println("Stock actualizado correctamente. Nuevo stock: " + p.getStock());
        } else {
            System.out.println("No se pudo actualizar el stock.");
        }
    }

    // ---------- Funciones de lectura con validaciones de entrada ----------
    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        String texto = scanner.nextLine();
        return texto.trim();
    }

    private static String leerTextoOpcional(String mensaje) {
        System.out.print(mensaje);
        String texto = scanner.nextLine();
        return texto.trim();
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine();
            try {
                return Integer.parseInt(entrada.trim());
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número entero válido.");
            }
        }
    }

    private static double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine();
            try {
                return Double.parseDouble(entrada.trim());
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número decimal válido (usa punto como separador).");
            }
        }
    }
}
