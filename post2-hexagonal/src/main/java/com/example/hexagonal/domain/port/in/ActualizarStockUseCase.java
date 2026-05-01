package com.example.hexagonal.domain.port.in;

import com.example.hexagonal.domain.model.Producto;

/** Puerto de entrada: caso de uso para actualizar el stock */
public interface ActualizarStockUseCase {
    Producto reducirStock(Long id, int cantidad);
}
