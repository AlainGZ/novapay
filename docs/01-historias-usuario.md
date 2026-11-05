# Historias de Usuario — NovaPay

Formato: Como [rol] quiero [acción] para [beneficio].
Criterios de aceptación en Gherkin (reutilizables en BDD/Cucumber). Prioridad MoSCoW.

## E1 — Identidad y acceso

### HU-01 · Registro de usuario `[Must]`
Como visitante quiero registrarme con correo y contraseña para obtener una cuenta de acceso.

```gherkin
Escenario: Registro exitoso
  Dado que no existe un usuario con el correo "ana@mail.com"
  Cuando envío registro con correo "ana@mail.com" y contraseña válida
  Entonces se crea el usuario con rol CLIENTE
  Y la contraseña se almacena como hash (nunca en texto plano)

Escenario: Correo duplicado
  Dado que ya existe un usuario con el correo "ana@mail.com"
  Cuando intento registrarme con ese mismo correo
  Entonces recibo un error 409 Conflict
```

### HU-02 · Login y emisión de JWT `[Must]`
Como usuario registrado quiero autenticarme para recibir un token JWT.

```gherkin
Escenario: Login correcto
  Dado un usuario registrado con credenciales válidas
  Cuando envío correo y contraseña correctos
  Entonces recibo un JWT firmado con expiración y mi rol en los claims

Escenario: Credenciales inválidas
  Cuando envío una contraseña incorrecta
  Entonces recibo 401 Unauthorized sin revelar si el correo existe
```

### HU-03 · Acceso protegido por rol `[Must]`
Como sistema quiero exigir un JWT válido en los endpoints de negocio para proteger los datos.

```gherkin
Escenario: Sin token
  Cuando llamo a un endpoint protegido sin header Authorization
  Entonces recibo 401 Unauthorized

Escenario: Token expirado o manipulado
  Cuando llamo con un JWT expirado o con firma inválida
  Entonces recibo 401 Unauthorized
```

## E2 — Cuentas

### HU-04 · Crear cuenta `[Must]`
Como cliente autenticado quiero abrir una cuenta para operar con ella.
- Se genera `account_number` único y saldo inicial 0.
- La cuenta queda asociada a mi `user_id`.

### HU-05 · Consultar saldo `[Must]`
Como cliente quiero ver el saldo de mi cuenta.
- Solo puedo consultar cuentas que me pertenecen (403 si es ajena).

## E3 — Operaciones financieras

### HU-06 · Depósito `[Must]`
Como cliente quiero depositar para aumentar mi saldo.
- Monto debe ser > 0 (400 si no).
- Saldo se incrementa de forma atómica y se registra un `transaction` tipo DEPOSIT.

### HU-07 · Retiro `[Must]`
```gherkin
Escenario: Retiro con fondos suficientes
  Dado una cuenta con saldo 100
  Cuando retiro 40
  Entonces el saldo queda en 60 y se registra la transacción como COMPLETED

Escenario: Fondos insuficientes
  Dado una cuenta con saldo 30
  Cuando retiro 50
  Entonces la operación se rechaza con 422 y el saldo no cambia
```

### HU-08 · Transferencia entre cuentas `[Must]`
```gherkin
Escenario: Transferencia exitosa
  Dado una cuenta origen con saldo 100 y una cuenta destino con saldo 0
  Cuando transfiero 70 de origen a destino
  Entonces origen queda en 30, destino en 70
  Y ambos movimientos quedan en una sola transacción ACID
  Y se publica el evento TransactionCompleted

Escenario: Misma cuenta
  Cuando el origen y el destino son la misma cuenta
  Entonces recibo 422 (operación no permitida)

Escenario: Concurrencia
  Dado una cuenta origen con saldo 100
  Cuando llegan dos transferencias simultáneas de 70 cada una
  Entonces solo una se aplica y la otra falla por conflicto de versión (no queda saldo negativo)
```

## E4 — Idempotencia y auditoría

### HU-09 · Idempotencia en transferencia `[Should]`
```gherkin
Escenario: Reintento con la misma Idempotency-Key
  Dado que ya ejecuté una transferencia con Idempotency-Key "abc-123"
  Cuando reenvío la misma petición con "abc-123"
  Entonces NO se ejecuta de nuevo y recibo el resultado original
```

### HU-10 · Historial / auditoría `[Must]`
Como cliente quiero ver mis movimientos para auditar mi actividad.
- Lista paginada desde el log de auditoría (DynamoDB), ordenada por fecha desc.

## E5 — Resiliencia y eventos

### HU-11 · Evaluación antifraude tolerante a fallos `[Should]`
```gherkin
Escenario: Antifraude caído
  Dado que el servicio antifraude no responde
  Cuando intento una transferencia
  Entonces el Circuit Breaker abre tras N fallos
  Y se aplica la política de fallback definida
  Y la API no se cuelga esperando
```

### HU-12 · Publicación de evento `[Should]`
Como plataforma quiero emitir `TransactionCompleted` para que otros sistemas reaccionen (EDA).
- El evento se publica solo si la transacción llegó a COMPLETED.

## Priorización MoSCoW
- Must: E1, E2, E3, HU-10
- Should: HU-09, HU-11, HU-12
- Could: observabilidad (health/metrics), multi-moneda
- Won't (por ahora): intereses, notificaciones