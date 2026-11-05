# Arquitectura Hexagonal — Componentes

```mermaid
flowchart LR
    subgraph IN[Adaptadores de entrada - infraestructura]
        rest[Reactive Web<br/>Router + Handlers]
        sec[Filtro JWT<br/>Spring Security]
    end

    subgraph APP[Aplicación - casos de uso]
        uc[TransferUseCase<br/>DepositUseCase<br/>WithdrawUseCase]
        pin{{Puertos de entrada}}
        pout{{Puertos de salida}}
    end

    subgraph DOM[Dominio - puro, sin frameworks]
        ent[Account · Transaction · User]
        vo[Money · AccountId]
        rules[Reglas de negocio]
    end

    subgraph OUT[Adaptadores de salida - infraestructura]
        r2dbc[R2DBC PostgreSQL]
        dyn[DynamoDB]
        af[Antifraude HTTP]
        pub[Event Publisher SNS]
    end

    rest --> pin --> uc
    sec --> rest
    uc --> ent
    uc --> vo
    uc --> rules
    uc --> pout
    pout --> r2dbc
    pout --> dyn
    pout --> af
    pout --> pub

    note[Regla de oro: las flechas apuntan hacia adentro.<br/>El dominio no conoce a nadie.]:::n
    classDef n fill:#fff3cd,color:#000,stroke:#f0ad4e;
```