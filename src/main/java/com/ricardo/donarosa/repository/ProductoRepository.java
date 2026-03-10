package com.ricardo.donarosa.repository;

import com.ricardo.donarosa.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigo(Integer codigo);

    Optional<Producto> findByNombreIgnoreCase(String nombre);

    boolean existsByCodigo(Integer codigo);

    boolean existsByNombreIgnoreCase(String nombre);
}