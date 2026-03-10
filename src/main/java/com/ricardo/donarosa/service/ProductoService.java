package com.ricardo.donarosa.service;

import com.ricardo.donarosa.model.Producto;
import com.ricardo.donarosa.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/*
Problemas encontrados durante el desarrollo:
1. Se unificó la lógica del inventario para la API REST y para el bot de Telegram.
2. Se agregaron validaciones para evitar cantidades negativas, precios inválidos
   y productos duplicados.
3. Se implementó la detección de stock crítico cuando un producto cae por debajo
   del 10 por ciento de la cantidad inicial declarada.
*/

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // ---------------------------------------------------------------
    // Métodos para la API REST
    // ---------------------------------------------------------------

    public List<Producto> obtenerProductos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> obtenerProductoPorId(Long id) {
        return productoRepository.findById(id);
    }

    public Producto crearProducto(Producto producto) {
        validarProducto(producto);

        if (productoRepository.existsByCodigo(producto.getCodigo())) {
            throw new RuntimeException("Ya existe un producto con ese código.");
        }

        if (productoRepository.existsByNombreIgnoreCase(producto.getNombre())) {
            throw new RuntimeException("Ya existe un producto con ese nombre.");
        }

        if (producto.getCantidadInicial() == null) {
            producto.setCantidadInicial(producto.getCantidad());
        }

        return productoRepository.save(producto);
    }

    public Producto actualizarProducto(Long id, Producto productoActualizado) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado."));

        if (productoActualizado.getPrecio() == null || productoActualizado.getPrecio() <= 0) {
            throw new RuntimeException("El precio debe ser mayor que cero.");
        }

        if (productoActualizado.getCantidad() == null || productoActualizado.getCantidad() < 0) {
            throw new RuntimeException("La cantidad no puede ser negativa.");
        }

        producto.setNombre(productoActualizado.getNombre());
        producto.setPrecio(productoActualizado.getPrecio());
        producto.setCantidad(productoActualizado.getCantidad());

        return productoRepository.save(producto);
    }

    public void eliminarProducto(Long id) {
        productoRepository.deleteById(id);
    }

    public List<Producto> obtenerProductosConStockBajo() {
        List<Producto> productos = productoRepository.findAll();

        return productos.stream()
                .filter(Producto::stockCritico)
                .toList();
    }

    public double valorTotalInventario() {
        List<Producto> productos = productoRepository.findAll();

        double total = 0;

        for (Producto p : productos) {
            total += p.getPrecio() * p.getCantidad();
        }

        return total;
    }

    // ---------------------------------------------------------------
    // Métodos para mostrar información en Telegram
    // ---------------------------------------------------------------

    public String obtenerInventarioTelegram() {
        StringBuilder respuesta = new StringBuilder("Inventario Dona Rosa\n\n");

        List<Producto> productos = productoRepository.findAll();

        for (Producto p : productos) {
            respuesta.append(p.getNombre())
                    .append(" - ")
                    .append(p.getCantidad())
                    .append(" | $")
                    .append(p.getPrecio())
                    .append("\n");
        }

        return respuesta.toString();
    }

    public String obtenerStockBajoTelegram() {
        List<Producto> bajos = obtenerProductosConStockBajo();

        if (bajos.isEmpty()) {
            return "No hay productos con stock bajo.";
        }

        StringBuilder respuesta = new StringBuilder("Productos con stock bajo\n\n");

        for (Producto p : bajos) {
            respuesta.append(p.getNombre())
                    .append(" - ")
                    .append(p.getCantidad())
                    .append("\n");
        }

        return respuesta.toString();
    }

    // ---------------------------------------------------------------
    // Comando Telegram: agregar producto
    // Formato: /agregar codigo nombre precio cantidad
    // ---------------------------------------------------------------

    public String agregarProductoTelegram(String comando) {
        try {
            String[] partes = comando.trim().split("\\s+");

            if (partes.length < 5) {
                return "Formato incorrecto.\nUsa: /agregar codigo nombre precio cantidad";
            }

            Integer codigo = Integer.parseInt(partes[1]);
            String nombre = partes[2];
            Double precio = Double.parseDouble(partes[3]);
            Integer cantidad = Integer.parseInt(partes[4]);

            if (precio <= 0) {
                return "El precio debe ser mayor que cero.";
            }

            if (cantidad < 0) {
                return "La cantidad no puede ser negativa.";
            }

            if (productoRepository.existsByCodigo(codigo)) {
                return "Ya existe un producto con ese codigo.";
            }

            if (productoRepository.existsByNombreIgnoreCase(nombre)) {
                return "Ya existe un producto con ese nombre.";
            }

            Producto producto = new Producto(codigo, nombre, precio, cantidad, cantidad);
            productoRepository.save(producto);

            return "Producto agregado correctamente.\n" +
                    "Nombre: " + nombre + "\n" +
                    "Precio: $" + precio + "\n" +
                    "Cantidad: " + cantidad;

        } catch (NumberFormatException e) {
            return "Error en los datos numericos.\nUsa: /agregar codigo nombre precio cantidad";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error al agregar el producto: " + e.getMessage();
        }
    }

    // ---------------------------------------------------------------
    // Comando Telegram: actualizar producto
    // Formato: /actualizar nombre cantidad
    // ---------------------------------------------------------------

    public String actualizarProductoTelegram(String comando) {
        try {
            String[] partes = comando.trim().split("\\s+");

            if (partes.length < 3) {
                return "Formato incorrecto.\nUsa: /actualizar nombre cantidad";
            }

            String nombre = partes[1];
            Integer nuevaCantidad = Integer.parseInt(partes[2]);

            if (nuevaCantidad < 0) {
                return "La cantidad no puede ser negativa.";
            }

            Producto producto = productoRepository.findByNombreIgnoreCase(nombre)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado."));

            producto.setCantidad(nuevaCantidad);
            productoRepository.save(producto);

            String respuesta = "Producto actualizado correctamente.\n" +
                    producto.getNombre() + " ahora tiene " + producto.getCantidad() + " unidades.";

            if (producto.stockCritico()) {
                respuesta += "\nAtencion: " + producto.getNombre() +
                        " esta por debajo del stock minimo del 10 por ciento.";
            }

            return respuesta;

        } catch (NumberFormatException e) {
            return "La cantidad debe ser un número válido.\nUsa: /actualizar nombre cantidad";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    // ---------------------------------------------------------------
    // Comando Telegram: eliminar producto
    // Formato: /eliminar nombre
    // ---------------------------------------------------------------

    public String eliminarProductoTelegram(String comando) {
        try {
            String[] partes = comando.trim().split("\\s+");

            if (partes.length < 2) {
                return "Formato incorrecto.\nUsa: /eliminar nombre";
            }

            String nombre = partes[1];

            Producto producto = productoRepository.findByNombreIgnoreCase(nombre)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado."));

            productoRepository.delete(producto);

            return "Producto eliminado correctamente: " + producto.getNombre();

        } catch (Exception e) {
            return e.getMessage();
        }
    }

    // ---------------------------------------------------------------
    // Validaciones internas
    // ---------------------------------------------------------------

    private void validarProducto(Producto producto) {
        if (producto.getPrecio() == null || producto.getPrecio() <= 0) {
            throw new RuntimeException("El precio debe ser mayor que cero.");
        }

        if (producto.getCantidad() == null || producto.getCantidad() < 0) {
            throw new RuntimeException("La cantidad no puede ser negativa.");
        }

        if (producto.getCantidadInicial() != null && producto.getCantidadInicial() < 0) {
            throw new RuntimeException("La cantidad inicial no puede ser negativa.");
        }
    }
}