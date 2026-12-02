# ADR-003: Versión de Spring Boot 3.5.16

- **Estado:** Aceptada
- **Fecha:** Sprint 3
- **Decisores:** equipo AgroValle Connect

## Contexto
Hasta el Sprint 2 el proyecto usaba Spring Boot 4.1.1. La especificación de la entrega del Tercer Corte exige Spring Boot 3.x
sobre Java 17 LTS.

## Decisión
Migrar a **Spring Boot 3.5.16**, la última versión de la línea 3.5 (publicada el 25 de junio de 2026 en Maven Central y
última versión de código abierto de esa generación). Cambios necesarios: la versión del `parent` en el `pom.xml` y la
dependencia de Flyway (`flyway-core` en lugar del starter propio de Boot 4). El código de aplicación y de pruebas solo usa
APIs compartidas por ambas generaciones (`@SpringBootTest`, MockMvc, Mockito, anotaciones Jackson de `com.fasterxml`), por
lo que no requirió cambios.

## Consecuencias
- (+) Cumple el requisito de Spring Boot 3.x.
- (−) La línea 3.5 ya no recibirá nuevas versiones de código abierto; migrar a 4.x queda como tarea futura (el código está
  preparado: solo habría que revertir estos dos cambios del `pom.xml`).
- Validación: `mvn clean verify` (Checkstyle, pruebas y JaCoCo) y el pipeline de CI.
