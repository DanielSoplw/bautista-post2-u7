package com.example.hexagonal.domain.port.in;

import com.example.hexagonal.domain.model.Producto;

/** Puerto de entrada: caso de uso para crear un producto */
public interface CrearProductoUseCase {
    Producto crear(Producto producto);
}
