# UQAI App – Backend

API REST en **Java 21** y **Spring Boot 3.5** para el módulo bancario de cuentas, pagos a comercios, devoluciones y movimientos.

## Stack tecnológico

- Java 21
- Spring Boot 3.5.16 (Web, Data JPA, Validation)
- PostgreSQL 17 (Docker)
- Springdoc OpenAPI 3 / Swagger UI (`2.8.15`)

## Requisitos previos

- JDK 21 (`JAVA_HOME` apuntando a Java 21)
- Docker y Docker Compose (o una instancia local de PostgreSQL)

## Levantar la solución localmente

### 1. Configurar variables de entorno

Copia la plantilla `.env.example` a `.env` en la raíz de `uqai-app-back`:

```bash
cp .env.example .env
```

> El archivo `.env` está excluido en `.gitignore` y es leído tanto por `docker compose` como por Spring Boot (`spring.config.import=optional:file:.env[.properties]`). Si ya tienes PostgreSQL corriendo en el puerto `5432`, cambia `POSTGRES_PORT=5433` y actualiza el puerto en `DB_URL` dentro de `.env`.

| Variable | Valor de ejemplo |
| --- | --- |
| `POSTGRES_DB` | `uqai_bank` |
| `POSTGRES_USER` | `uqai_user` |
| `POSTGRES_PASSWORD` | `uqai_password` |
| `POSTGRES_PORT` | `5432` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/uqai_bank` |
| `DB_USERNAME` | `uqai_user` |
| `DB_PASSWORD` | `uqai_password` |
| `SERVER_PORT` | `8080` |

### 2. Levantar PostgreSQL con Docker

Desde la raíz de `uqai-app-back`:

```bash
docker compose up -d
docker compose ps
```

El servicio `postgres` debe quedar en estado `healthy`.

Comandos útiles de Docker:
- Ver logs: `docker compose logs -f postgres`
- Detener conservando datos: `docker compose down`
- Detener y reiniciar volumen desde cero: `docker compose down -v`

### 3. Ejecutar el backend

En Linux/macOS/Git Bash:

```bash
./mvnw spring-boot:run
```

En Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

> Hibernate crea/actualiza automáticamente las tablas (`spring.jpa.hibernate.ddl-auto=update`) al iniciar la aplicación.

## Datos iniciales de prueba

Al arrancar por primera vez (cuando las tablas están vacías), [`DataInitializer`](./src/main/java/com/uqai/app/shared/config/DataInitializer.java) carga automáticamente:

- **2 clientes**: `Ana García` (`1712345678`) y `Carlos Mendoza` (`0987654321`)
- **3 cuentas con saldo**:
  - `1001-0001-001` (`$1500.00` — Ana García)
  - `1001-0001-002` (`$350.00` — Ana García)
  - `1002-0001-001` (`$800.00` — Carlos Mendoza)
- **4 comercios**: `Supermercado La Favorita`, `Farmacia Cruz Azul`, `Cafetería Central`, `Tienda Tech UQAI`

## Documentación OpenAPI / Swagger

Con el servidor corriendo, la documentación interactiva y el contrato JSON para el frontend Angular y sistemas internos del banco están disponibles en:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Contrato OpenAPI (JSON):** `http://localhost:8080/v3/api-docs`

## Arquitectura por features (`com.uqai.app`)

Cada módulo sigue una estructura en capas (`controller`, `service`, `repository`, `entity`, `dto`). Monolito modular por capas.:

- `customer`: Clientes titulares de cuentas (`GET /api/customers`, `GET /api/customers/{id}`)
- `account`: Cuentas y saldos (`GET /api/accounts?customerId=...`, `GET /api/accounts/{id}`)
- `merchant`: Comercios destinatarios (`GET /api/merchants`)
- `payment`: Pagos desde cuentas hacia comercios (`GET /api/payments?accountId=...`, `GET /api/payments/{id}`, `POST /api/payments`)
- `refund`: Devoluciones totales o parciales (`GET /api/refunds/payment/{paymentId}`, `POST /api/refunds`)
- `movement`: Historial de movimientos `PAGO` | `DEVOLUCION` (`GET /api/movements/account/{accountId}`)
- `shared`: Excepciones globales (`GlobalExceptionHandler`), formato estándar de respuesta/error (`ApiResponse`, `ApiError`), CORS, OpenAPI y carga inicial
