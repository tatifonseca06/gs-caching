# Spring Boot Caching — Proxy Pattern Demo

Proyecto universitario que implementa **caching con Spring Boot** usando el **Patrón de Diseño Proxy**, con un frontend interactivo para visualizar el comportamiento del caché en tiempo real.

---

## Objetivo

Implementar la abstracción de caché de Spring sobre un repositorio de libros, aplicando explícitamente el **Patrón Proxy** para interceptar y cachear las llamadas al repositorio real, y exponer la funcionalidad a través de una API REST con un frontend web.

---

## Patrón Proxy — Arquitectura

```
Frontend (Client)
      |
      v
BookRepositoryProxy   <-- PROXY: revisa el HashMap antes de llamar al real
      |   \
      |    --> HashMap cache (hit: retorna al instante)
      |
      v
SimpleBookRepository  <-- REAL SUBJECT: simula latencia de 3 segundos
```

| Rol en el patrón | Clase |
|---|---|
| **Subject (interfaz)** | `BookRepository` |
| **Real Subject** | `SimpleBookRepository` — tarda 3s por llamada |
| **Proxy** | `BookRepositoryProxy` — cachea con `HashMap` |
| **Client** | `BookController` / `AppRunner` — solo conoce la interfaz |

El cliente **no sabe** que hay un proxy. Solo depende de `BookRepository`. El proxy intercepta cada llamada, verifica si el resultado ya está en caché, y solo delega al repositorio real cuando hay un *cache miss*.

---

## Estructura del Proyecto

```
src/main/java/com/example/caching/
├── Book.java                   Modelo del libro (isbn, title)
├── BookRepository.java         Interfaz Subject del patrón
├── SimpleBookRepository.java   Real Subject — simula 3s de latencia
├── BookRepositoryProxy.java    PROXY — cachea con HashMap
├── BookController.java         REST API (GET /api/books/{isbn}, DELETE /api/books/cache)
├── AppRunner.java              Runner de consola que llama el repositorio 6 veces
└── CachingApplication.java     Main con @SpringBootApplication + @EnableCaching

src/main/resources/
├── application.properties
└── static/index.html           Frontend web
```

---

## Cómo funciona el caché

1. **Primera llamada** a un ISBN → CACHE MISS → el proxy delega a `SimpleBookRepository` (3 segundos) → guarda el resultado en el `HashMap`
2. **Llamadas siguientes** al mismo ISBN → CACHE HIT → el proxy retorna el resultado desde el `HashMap` de forma instantánea (<10ms)
3. El `BookController` también usa `@EnableCaching` de Spring como capa adicional de caché declarativo con `@Cacheable`

---

## API REST

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/books/{isbn}` | Obtiene un libro por ISBN (pasa por el proxy) |
| `GET` | `/api/books/cache/status` | Estado actual del caché del proxy |
| `DELETE` | `/api/books/cache` | Limpia el caché del proxy |

### Ejemplo de respuesta `GET /api/books/isbn-1234`

```json
{
  "book": { "isbn": "isbn-1234", "title": "Some book" },
  "fromCache": false,
  "elapsedMs": 3002,
  "cacheSize": 1
}
```

---

## Frontend

El frontend (servido en `http://localhost:8080`) permite:

- **Buscar libros** por ISBN y ver si la respuesta vino del caché o del repositorio real
- **Visualizar el tiempo de respuesta** con una barra de progreso (naranja = lento, verde = cacheado)
- **Limpiar el caché** para forzar un nuevo cache miss
- **Ver el log de actividad** con cada HIT y MISS en tiempo real

![Cache MISS — primera llamada tarda ~3000ms]
![Cache HIT — segunda llamada tarda <10ms]

---

## Requisitos

- Java 17+
- Maven 3.5+

## Cómo correr

```bash
# Clonar el repositorio
git clone https://github.com/tatifonseca06/gs-caching.git
cd gs-caching

# Correr la aplicación
mvn spring-boot:run
```

Luego abrir `http://localhost:8080` en el navegador.

---

## Tecnologías

- **Spring Boot 3.2** — framework principal
- **Spring Cache Abstraction** — `@EnableCaching`, `@Cacheable`
- **Spring Web (Tomcat)** — servidor embebido y REST API
- **HTML / CSS / JavaScript** — frontend vanilla sin dependencias externas
- **Patrón de Diseño Proxy** — implementado manualmente en `BookRepositoryProxy`
