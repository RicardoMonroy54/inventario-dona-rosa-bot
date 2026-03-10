package com.ricardo.donarosa.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

/*
Problemas encontrados durante el desarrollo:
1. Fue necesario guardar la cantidadInicial para calcular el 10 por ciento
   del stock mínimo solicitado en el caso de estudio.
2. Se agregaron validaciones para evitar precios o cantidades inválidas.
3. Esta entidad representa la tabla productos en la base de datos.
*/

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El código es obligatorio")
    @Column(unique = true, nullable = false)
    private Integer codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, unique = true)
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1, message = "El precio debe ser mayor que cero")
    @Column(nullable = false)
    private Double precio;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    @Column(nullable = false)
    private Integer cantidad;

    @NotNull(message = "La cantidad inicial es obligatoria")
    @Min(value = 0, message = "La cantidad inicial no puede ser negativa")
    @Column(nullable = false)
    private Integer cantidadInicial;

    public Producto() {
    }

    public Producto(Integer codigo, String nombre, Double precio, Integer cantidad, Integer cantidadInicial) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.cantidadInicial = cantidadInicial;
    }

    public Long getId() {
        return id;
    }

    public Integer getCodigo() {
        return codigo;
    }

    public void setCodigo(Integer codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Integer getCantidadInicial() {
        return cantidadInicial;
    }

    public void setCantidadInicial(Integer cantidadInicial) {
        this.cantidadInicial = cantidadInicial;
    }

    public boolean stockCritico() {
        return cantidad <= Math.ceil(cantidadInicial * 0.10);
    }

    public double valorInventario() {
        return precio * cantidad;
    }
}