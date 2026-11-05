# Secuencia — Transferencia

```mermaid
sequenceDiagram
    actor C as Cliente
    participant API as Web (WebFlux)
    participant UC as TransferUseCase
    participant IDK as DynamoDB (idempotencia)
    participant AF as Antifraude (Resilience4j)
    participant DB as PostgreSQL
    participant EV as SNS/EventBridge

    C->>API: POST /transfers (JWT, Idempotency-Key, body)
    API->>API: Valida JWT
    API->>UC: ejecutar(transferencia)
    UC->>IDK: ¿existe Idempotency-Key?
    alt Ya procesada
        IDK-->>UC: resultado previo
        UC-->>API: 200 (resultado original)
    else Nueva
        UC->>AF: evaluarRiesgo() [CircuitBreaker + Retry]
        AF-->>UC: aprobado / fallback
        UC->>DB: cargar cuentas (version)
        UC->>UC: validar fondos, monto>0, cuentas distintas
        UC->>DB: debitar origen + acreditar destino (1 tx ACID, chequeo de version)
        UC->>IDK: guardar clave + auditoría
        UC->>EV: publicar TransactionCompleted
        UC-->>API: 201 Created
    end
    API-->>C: respuesta
```