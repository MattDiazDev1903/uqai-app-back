# uqai-app-back

Backend en Java 21 + Spring Boot 3.5 para el módulo bancario de pagos, devoluciones y movimientos de cuenta.

## Base de datos PostgreSQL con Docker

El archivo [`docker-compose.yml`](./docker-compose.yml) define una instancia local de PostgreSQL 17 lista para usar con la configuración por defecto de [`application.properties`](./src/main/resources/application.properties).

### 1. Levantar PostgreSQL

Desde la raíz de este repositorio (`uqai-app-back`):

```bash
docker compose up -d
```

### 2. Verificar que esté listo

```bash
docker compose ps
```

El servicio `postgres` debe aparecer en estado `healthy`.

### 3. Variables de entorno (`.env`)

Antes de levantar la base o el backend, copia la plantilla de variables de entorno:

```bash
cp .env.example .env
```

El archivo `.env` está excluido en `.gitignore` y es leído automáticamente tanto por `docker compose` como por Spring Boot (`spring.config.import=optional:file:.env[.properties]`). Si ya tienes PostgreSQL corriendo en el puerto `5432`, ajusta `POSTGRES_PORT=5433` y el puerto en `DB_URL` dentro de tu `.env`.

| Variable | Ejemplo |
| --- | --- |
| `POSTGRES_DB` | `uqai_bank` |
| `POSTGRES_USER` | `uqai_user` |
| `POSTGRES_PASSWORD` | `uqai_password` |
| `POSTGRES_PORT` | `5432` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/uqai_bank` |
| `DB_USERNAME` | `uqai_user` |
| `DB_PASSWORD` | `uqai_password` |
| `SERVER_PORT` | `8080` |

### 4. Comandos útiles

- Ver logs de PostgreSQL: `docker compose logs -f postgres`
- Conectarse por `psql` dentro del contenedor: `docker compose exec postgres psql -U uqai_user -d uqai_bank`
- Detener el contenedor conservando los datos: `docker compose down`
- Detener y borrar el volumen de datos (reinicio limpio): `docker compose down -v`

## Ejecutar el backend

```bash
./mvnw spring-boot:run
```

En Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## Documentación OpenAPI / Swagger

Con el backend en ejecución, la documentación interactiva y el contrato OpenAPI para el frontend Angular y otros sistemas internos del banco quedan disponibles en:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Especificación OpenAPI (JSON):** `http://localhost:8080/v3/api-docs`

## Estructura por features (`com.uqai.app`)

- `customer`: Clientes titulares de cuentas (`/api/customers`)
- `account`: Cuentas bancarias y saldos (`/api/accounts`)
- `merchant`: Comercios destinatarios (`/api/merchants`)
- `payment`: Pagos desde cuenta hacia comercio (`/api/payments`)
- `refund`: Devoluciones totales o parciales sobre pagos (`/api/refunds`)
- `movement`: Historial de movimientos (`PAGO` | `DEVOLUCION`) (`/api/movements`)
- `shared`: Manejo global de excepciones y configuración CORS
