package com.ricardo.donarosa.config;

import com.ricardo.donarosa.model.Producto;
import com.ricardo.donarosa.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner cargarDatos(ProductoRepository productoRepository) {
        return args -> {
            if (productoRepository.count() == 0) {
                productoRepository.save(new Producto(1, "Peras", 4000.0, 65, 65));
                productoRepository.save(new Producto(2, "Limones", 1500.0, 25, 25));
                productoRepository.save(new Producto(3, "Moras", 2000.0, 30, 30));
                productoRepository.save(new Producto(4, "Piñas", 3000.0, 15, 15));
                productoRepository.save(new Producto(5, "Tomates", 1000.0, 30, 30));
                productoRepository.save(new Producto(6, "Fresas", 3000.0, 12, 12));
                productoRepository.save(new Producto(7, "Frunas", 300.0, 50, 50));
                productoRepository.save(new Producto(8, "Galletas", 500.0, 400, 400));
                productoRepository.save(new Producto(9, "Chocolates", 1200.0, 500, 500));
                productoRepository.save(new Producto(10, "Arroz", 1200.0, 60, 60));

                System.out.println("Productos iniciales cargados correctamente");
            }
        };
    }
}