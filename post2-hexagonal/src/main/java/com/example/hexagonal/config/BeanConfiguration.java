package com.example.hexagonal.config;

import com.example.hexagonal.domain.port.out.ProductoRepositoryPort;
import com.example.hexagonal.domain.service.ProductoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Spring — único punto donde el framework "conoce" el dominio.
 * Registra ProductoDomainService como Bean ya que es una clase Java pura
 * sin @Service.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public ProductoDomainService productoDomainService(
            ProductoRepositoryPort repositoryPort) {
        return new ProductoDomainService(repositoryPort);
    }
}
