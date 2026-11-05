# Modelo de datos

## PostgreSQL (relacional)

```mermaid
erDiagram
    USERS ||--o{ ACCOUNTS : posee
    ACCOUNTS ||--o{ TRANSACTIONS : "origen/destino"

    USERS {
        uuid id PK
        string email UK
        string password_hash
        string role
        timestamptz created_at
    }
    ACCOUNTS {
        uuid id PK
        uuid user_id FK
        string account_number UK
        numeric balance
        string currency
        bigint version "bloqueo optimista"
        timestamptz created_at
    }
    TRANSACTIONS {
        uuid id PK
        uuid source_account_id FK "null en depósito"
        uuid destination_account_id FK "null en retiro"
        string type "DEPOSIT|WITHDRAWAL|TRANSFER"
        numeric amount
        string status "PENDING|COMPLETED|REJECTED"
        timestamptz created_at
    }
```

## DynamoDB (NoSQL — diseño por patrón de acceso)

| Tabla | Partition Key | Sort Key | Atributos | Patrón de acceso |
|-------|---------------|----------|-----------|------------------|
| `idempotency_keys` | `idempotencyKey` | — | `status`, `transactionId`, `ttl` | Saber si una operación ya se ejecutó (O(1)) |
| `audit_log` | `accountId` | `createdAt#transactionId` | `type`, `amount`, `result` | Listar movimientos de una cuenta por fecha (HU-10) |