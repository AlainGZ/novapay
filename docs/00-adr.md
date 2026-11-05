# Decisiones de Arquitectura (ADR)

| #      | Decisión | Razón |
|--------|----------|-------|
| ADR-01 | Arquitectura Hexagonal (puertos y adaptadores), multi-módulo Gradle | Separa dominio/aplicación/infraestructura; estándar del ecosistema |
| ADR-02 | Stack reactivo: WebFlux + R2DBC + AWS SDK async | No bloquear hilos de punta a punta |
| ADR-03 | Consistencia del saldo con bloqueo optimista (columna `version`) en PostgreSQL | Maneja concurrencia sin bloquear la fila |
| ADR-04 | Idempotencia vía header `Idempotency-Key` + tabla en DynamoDB | Evita doble cobro ante reintentos |
| ADR-05 | Resiliencia con Resilience4j (Circuit Breaker + Retry) hacia el servicio antifraude | Tolerancia a fallos sin tumbar la transacción |
| ADR-06 | Evento `TransactionCompleted` publicado a SNS/EventBridge | Arquitectura orientada a eventos (EDA) |
| ADR-07 | El dinero se modela con un Value Object `Money` (nunca `double`) | Evita errores de redondeo |

## Stack

- Java 21 (LTS)
- Spring Boot 3.5.16
- Gradle 8.14.6 (wrapper), Kotlin DSL, multi-módulo
- PostgreSQL + R2DBC, DynamoDB, Resilience4j, Testcontainers
- Docker, Kubernetes, Terraform, GitHub Actions