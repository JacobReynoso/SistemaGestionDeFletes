# Sistema de Gestión de Fletes

Backend del sistema de gestión de fletes de **UFLETSA** (Ciudad Guzmán, Jalisco). Es una API REST desarrollada con Java 21, Spring Boot 3.5 y PostgreSQL 16.

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 21 |
| Docker Desktop (con Compose) | 24 o superior |

No es necesario instalar Maven, porque el proyecto incluye **Maven Wrapper** (`mvnw` / `mvnw.cmd`), que descarga Maven 3.9.16 automáticamente.

## Levantar el sistema

```bash
docker compose up --build
```

- API: `http://localhost:8080`
- Health check: `http://localhost:8080/actuator/health`

Para detener los contenedores, usa `docker compose down`. Si además quieres borrar los datos, usa `docker compose down -v`.

## Ejecutar las pruebas

Las pruebas de integración levantan un PostgreSQL temporal con Testcontainers, así que Docker debe estar en ejecución.

```bash
# Windows
mvnw.cmd verify
# Linux / macOS
./mvnw verify
```

## Variables de entorno

| Variable | Valor por defecto |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `5432` |
| `DB_NAME` | `fletes` |
| `DB_USER` | `fletes` |
| `DB_PASSWORD` | `fletes` |
| `SERVER_PORT` | `8080` |

## Estructura

```
src/main/java/mx/edu/tecnm/fletes/
├── config/  security/  common/
├── cliente/  cotizacion/  servicio/  seguimiento/  factura/
├── unidad/  operador/  mantenimiento/  ruta/  tarifa/
src/main/resources/
├── application.yml
└── db/migration/
```

Cada paquete de negocio contiene su controlador, servicio, repositorio, entidad y DTOs.
