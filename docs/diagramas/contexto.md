# C4 — Contexto (Nivel 1)

```mermaid
flowchart TB
    cliente([Cliente / App móvil]):::person
    subgraph sistema[Sistema NovaPay]
        api[NovaPay API<br/>Microservicio WebFlux]:::system
    end
    antifraude[Servicio Antifraude<br/>sistema externo simulado]:::ext
    pg[(PostgreSQL<br/>cuentas y transacciones)]:::db
    ddb[(DynamoDB<br/>idempotencia y auditoría)]:::db
    bus[[SNS / EventBridge<br/>bus de eventos]]:::ext

    cliente -->|HTTPS + JWT| api
    api -->|consulta riesgo| antifraude
    api -->|R2DBC| pg
    api -->|AWS SDK async| ddb
    api -->|publica TransactionCompleted| bus

    classDef person fill:#08427b,color:#fff;
    classDef system fill:#1168bd,color:#fff;
    classDef ext fill:#999,color:#fff;
    classDef db fill:#2d6a4f,color:#fff;
```