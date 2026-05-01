package com.example.hexagonal.domain.port.out;

import com.example.hexagonal.domain.model.Producto;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: define lo que el dominio necesita de la persistencia.
 * El dominio NO sabe cómo está implementado — podría ser JPA, MongoDB, archivo, etc.
 */
public interface ProductoRepositoryPort {
    Producto guardar(Producto producto);
    Optional<Producto> buscarPorId(Long id);
    List<Producto> buscarTodos();
    void eliminar(Long id);
}
