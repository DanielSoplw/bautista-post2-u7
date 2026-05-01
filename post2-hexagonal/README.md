# Módulo de Productos — Arquitectura Hexagonal (Ports & Adapters)

Laboratorio Post-Contenido 2 | Unidad 7: Patrones Arquitectónicos I  
Ingeniería de Sistemas — Universidad Francisco de Paula Santander

## Arquitectura Implementada

Este proyecto implementa un módulo de gestión de productos con **Arquitectura Hexagonal** (Ports & Adapters), donde el dominio es completamente independiente de frameworks y detalles técnicos.

```
         ┌─────────────────────────────────────┐
HTTP ───► │   ADAPTADOR WEB (Driving Adapter)   │
         │       ProductoController             │
         └──────────────┬──────────────────────┘
                        │ usa puertos de entrada
         ┌──────────────▼──────────────────────┐
         │         HEXÁGONO (DOMINIO)           │
         │                                      │
         │  Puertos de Entrada (interfaces):    │
         │  · CrearProductoUseCase              │
         │  · ListarProductosUseCase            │
         │  · ActualizarStockUseCase            │
         │                                      │
         │  Servicio de Dominio:                │
         │  · ProductoDomainService             │
         │    (POJO puro, sin @Service)         │
         │                                      │
         │  Modelo: Producto (sin JPA)          │
         │  Excepciones de dominio              │
         │                                      │
         │  Puerto de Salida (interfaz):        │
         │  · ProductoRepositoryPort            │
         └──────────────┬──────────────────────┘
                        │ implementado por
         ┌──────────────▼──────────────────────┐
         │  ADAPTADOR JPA (Driven Adapter)      │
         │  · ProductoRepositoryAdapter         │
         │  · ProductoJpaEntity (con @Entity)   │
         │  · ProductoJpaRepository             │
         └─────────────────────────────────────┘
                        │
                   [H2 Database]
```

### Principio clave: el dominio no conoce a los adaptadores. Los adaptadores conocen al dominio.

## Prerrequisitos

- Java JDK 17+
- Maven 3.8+

## Ejecución

```bash
# Clonar el repositorio
git clone https://github.com/TU_USUARIO/apellido-post2-u7.git
cd apellido-post2-u7

# Compilar
mvn clean package

# Ejecutar
mvn spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.  
La consola H2 está en `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:hexagonaldb`).

## Endpoints

| Método | Ruta | Descripción | Respuesta |
|--------|------|-------------|-----------|
| GET | `/api/productos` | Lista todos los productos | 200 OK |
| GET | `/api/productos/{id}` | Obtiene un producto por ID | 200 / 404 |
| POST | `/api/productos` | Crea un nuevo producto | 201 Created |
| PATCH | `/api/productos/{id}/stock?cantidad=N` | Reduce el stock | 200 / 400 |

## Pruebas con curl

```bash
# Listar productos (lista vacía al inicio)
curl -X GET http://localhost:8080/api/productos

# Crear producto
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Laptop","descripcion":"Portátil gamer","precio":2500000,"stock":10}'

# Obtener producto por ID
curl -X GET http://localhost:8080/api/productos/1

# Reducir stock (exitoso)
curl -X PATCH "http://localhost:8080/api/productos/1/stock?cantidad=3"

# Stock insuficiente (retorna 400 Bad Request)
curl -X PATCH "http://localhost:8080/api/productos/1/stock?cantidad=9999"

# Precio inválido (retorna 400 Bad Request)
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"X","descripcion":"Y","precio":0,"stock":5}'

# ID inexistente (retorna 404 Not Found)
curl -X GET http://localhost:8080/api/productos/999
```

## Ejecutar Pruebas Unitarias

```bash
mvn test
```

Las pruebas unitarias de `ProductoDomainServiceTest` validan el dominio **sin levantar Spring Boot** — demuestran la independencia del dominio.

## Estructura de Paquetes

```
src/main/java/com/example/hexagonal/
├── HexagonalApplication.java
├── domain/                          ← Sin imports de Spring ni JPA
│   ├── model/
│   │   ├── Producto.java            ← POJO puro
│   │   ├── StockInsuficienteException.java
│   │   ├── ProductoNotFoundException.java
│   │   └── PrecioInvalidoException.java
│   ├── port/
│   │   ├── in/
│   │   │   ├── CrearProductoUseCase.java
│   │   │   ├── ListarProductosUseCase.java
│   │   │   └── ActualizarStockUseCase.java
│   │   └── out/
│   │       └── ProductoRepositoryPort.java
│   └── service/
│       └── ProductoDomainService.java  ← Java puro, sin @Service
├── adapter/
│   ├── in/web/
│   │   ├── ProductoController.java     ← Driving adapter (REST)
│   │   └── GlobalExceptionHandler.java
│   └── out/persistence/
│       ├── ProductoJpaEntity.java      ← @Entity vive aquí
│       ├── ProductoJpaRepository.java
│       └── ProductoRepositoryAdapter.java ← Driven adapter
└── config/
    └── BeanConfiguration.java          ← Wiring de Spring
```

## Diferencias con Arquitectura en Capas (Post-Contenido 1)

| Aspecto | Capas (Post-1) | Hexagonal (Post-2) |
|---------|---------------|-------------------|
| Dominio | Conoce JPA (`@Entity`) | POJO puro, sin dependencias |
| Puertos | No existen | Interfaces en `domain/port/` |
| Pruebas dominio | Requiere Spring | JUnit simple sin contexto |
| Cambiar BD | Modificar dominio | Solo cambiar adaptador |
