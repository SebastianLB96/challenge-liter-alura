# Catálogo de Libros (Final) - Spring Boot CLI + Gutendex

Incluye:
- **CLI** con colores ANSI y validaciones
- **WebClient** con **paginación** (importar múltiples páginas)
- **JPA** + **Flyway** (V1 schema con índices y constraints)
- **H2** por defecto; **PostgreSQL** en perfil `prod` (password = **ALURA**)
- **Exportación** de libros a **JSON** y **CSV**
- Entidades en inglés (`Book`, `Author`) con normalización de autores

## Requisitos
- Java 17+
- Maven 3.8+

## Ejecutar (H2, por defecto)
```bash
mvn -q spring-boot:run
```

## Ejecutar con PostgreSQL (perfil prod)
1) Asegúrate de tener la BD `alura_literatura` creada en tu Postgres local y el usuario `postgres` con password **ALURA**.
2) Ejecuta:
```bash
mvn -q spring-boot:run -Dspring-boot.run.profiles=prod
```

## Menú
1) Buscar libros (1 página)
2) Importar resultados en múltiples páginas
3) Agregar libro por ID de Gutendex
4) Listar libros guardados
5) Listar autores guardados
6) Autores vivos en un año
7) Libros por idioma (ISO 639-1)
8) Top N por descargas
9) Exportar libros guardados a JSON/CSV
0) Salir
# callenger-liter-alura
# callenger-liter-alura
