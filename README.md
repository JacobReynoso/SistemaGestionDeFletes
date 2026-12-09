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

- API: `http://localhost:8080/api/v1`
- Documentación (Swagger UI): `http://localhost:8080/swagger-ui.html`
- Health check: `http://localhost:8080/actuator/health`

## Datos de demostración

Con `docker compose up` la base de datos se carga con los datos semilla del Apéndice A de la propuesta:

- 6 clientes: 3 agroindustrias, 2 comercios y 1 particular.
- 8 unidades: 3 tractocamiones, 2 torton, 2 rabón y 1 pick-up.
- 4 remolques y 6 operadores. Un operador tiene la licencia por vencer, para mostrar la alerta.
- 6 rutas desde Ciudad Guzmán: Guadalajara, Manzanillo, Zamora, Colima, CDMX y Sayula.
- Tarifas por ruta y tipo de unidad.
- 10 fletes: 2 cotizados, 1 confirmado, 2 asignados, 2 en tránsito, 2 entregados y 1 facturado.

Las fechas de los servicios se calculan a partir del día en que se levanta el sistema. Para volver a empezar con los datos originales:

```bash
docker compose down -v && docker compose up --build
```

Las pruebas automatizadas no cargan estos datos: trabajan sobre una base limpia.

## Credenciales de prueba

| Rol | Email | Contraseña |
|---|---|---|
| ADMIN | `admin@ufletsa.com.mx` | `Admin123!` |
| DISPATCHER | `despacho@ufletsa.com.mx` | `Despacho123!` |
| CONTADOR | `contador@ufletsa.com.mx` | `Contador123!` |
| CLIENTE (Agrícola Zapotlán) | `compras@agricolazapotlan.mx` | `Cliente123!` |
| OPERADOR (Ramón Ortiz) | `ramon.ortiz@ufletsa.com.mx` | `Operador123!` |

El administrador se crea al arrancar si no existe ninguno; sus credenciales se cambian con `ADMIN_EMAIL` y `ADMIN_PASSWORD`. El administrador registra nuevos usuarios con `POST /api/v1/auth/registro`. Los roles disponibles son `ADMIN`, `DISPATCHER`, `CLIENTE`, `CONTADOR` y `OPERADOR`. Un usuario `CLIENTE` se registra con `clienteId` y un `OPERADOR` con `operadorId`.

Consulta pública sin sesión, por ejemplo: `GET http://localhost:8080/api/v1/publico/servicios/FL-2026-004`. El año del folio es el año en curso.

## Uso rápido

```http
POST /api/v1/auth/login
Content-Type: application/json

{ "email": "admin@ufletsa.com.mx", "password": "Admin123!" }
```

El token devuelto se envía en cada solicitud con el encabezado `Authorization: Bearer <token>`.

La colección de Postman está en `postman/SistemaGestionFletes.postman_collection.json`. Se importa en Postman y se ejecuta completa con el *Runner*.

## Endpoints disponibles

| Recurso | Endpoints | Roles |
|---|---|---|
| Auth | `POST /auth/login` · `POST /auth/registro` | Público · ADMIN |
| Usuarios | `GET /usuarios` · `GET /usuarios/{id}` · `PUT /usuarios/{id}` | ADMIN |
| Clientes | CRUD en `/clientes` (DELETE = baja lógica) | ADMIN, DISPATCHER |
| Unidades | CRUD en `/unidades` (filtros `tipo`, `estatus`; DELETE = baja) | ADMIN, DISPATCHER |
| Remolques | CRUD en `/remolques` (`unidadId` asigna el remolque a un tractocamión) | ADMIN |
| Operadores | CRUD en `/operadores` · `GET /operadores/licencias-por-vencer?dias=30` | ADMIN, DISPATCHER |
| Mantenimientos | CRUD en `/mantenimientos` · `POST /{id}/iniciar` · `POST /{id}/completar` · `POST /{id}/cancelar` · `GET /mantenimientos/proximos?dias=15` | ADMIN |
| Rutas | CRUD en `/rutas` (DELETE = baja lógica) | ADMIN, DISPATCHER |
| Tarifas | CRUD en `/tarifas` · `GET /tarifas/vigente?rutaId&tipoUnidad&fecha` | ADMIN |
| Cotizaciones | `POST /cotizaciones` · `GET /cotizaciones` · `GET /cotizaciones/{id}` · `POST /{id}/cancelar` | CLIENTE (solo las suyas), DISPATCHER |
| | `POST /cotizaciones/{id}/confirmar` (crea el servicio) | DISPATCHER |
| Servicios | `GET /servicios` · `GET /servicios/{id}` (estado + historial) · `GET /{id}/seguimiento` | DISPATCHER; CLIENTE los suyos; OPERADOR los asignados; CONTADOR consulta |
| | `POST /servicios` (desde una cotización) · `POST /servicios/{id}/asignar` | DISPATCHER |
| | `POST /{id}/seguimiento` (SALIDA, EN_RUTA, LLEGADA, INCIDENCIA, REANUDACION) · `POST /{id}/entregar` | DISPATCHER, OPERADOR asignado |
| | `POST /servicios/{id}/cancelar` (con motivo; desde CONFIRMADO, ASIGNADO o INCIDENCIA) | DISPATCHER |
| Seguimiento público | `GET /publico/servicios/{folio}` (estado e historial, sin datos personales) | Público |
| Facturas | `POST /facturas` (servicio ENTREGADO; IVA 16 %) · `GET /facturas` · `GET /facturas/{id}` · `POST /facturas/{id}/pago` | CONTADOR |
| Reportes | `GET /reportes/servicios?desde&hasta` · `GET /reportes/ingresos?desde&hasta` · `GET /reportes/uso-unidades?desde&hasta` (por defecto, el mes en curso) | ADMIN, CONTADOR |
| Disponibilidad | `GET /unidades/disponibles?desde&hasta&tipo&pesoKg` | ADMIN, DISPATCHER |

### Ciclo de vida del servicio

`CONFIRMADO → ASIGNADO → EN_TRANSITO ⇄ INCIDENCIA → ENTREGADO → FACTURADO`, y `CANCELADO` desde CONFIRMADO, ASIGNADO o INCIDENCIA. El evento SALIDA inicia el viaje, INCIDENCIA lo detiene y REANUDACION lo retoma. Al asignar, se valida que la unidad sea del tipo cotizado, tenga capacidad, no esté en taller ni tenga mantenimiento programado en esas fechas, y que ni la unidad ni el operador tengan otro servicio que se cruce. También se valida que la licencia del operador siga vigente al terminar el viaje.

### Cálculo de la cotización

`monto = precio base + precio por km × distancia de la ruta`, con la tarifa vigente de la ruta. Si la solicitud no indica `tipoUnidad`, se elige el tipo más pequeño (PICKUP → RABON → TORTON → TRACTOCAMION) que tenga, a la vez, una unidad activa con capacidad para el peso y una tarifa vigente en la ruta.

La factura registra subtotal, IVA y total con un folio fiscal (UUID) generado por el sistema; el timbrado CFDI ante el SAT queda fuera del alcance, como indica la propuesta.

Todos los errores tienen la misma forma:

```json
{ "timestamp": "2026-12-08T18:00:00Z", "status": 409, "message": "Ya existe un cliente con el RFC ...", "path": "/api/v1/clientes" }
```

Para detener los contenedores, usa `docker compose down`. Si además quieres borrar los datos, usa `docker compose down -v`.

## Ejecutar las pruebas

Las pruebas de integración levantan un PostgreSQL temporal con Testcontainers, así que Docker debe estar en ejecución.

```bash
# Windows
mvnw.cmd verify
# Linux / macOS
./mvnw verify
```

### Cobertura

`mvnw verify` genera el reporte de JaCoCo en `target/site/jacoco/index.html`. La compilación falla si la cobertura de líneas de las clases de servicio baja del 70 %.

## Variables de entorno

| Variable | Valor por defecto |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `5432` |
| `DB_NAME` | `fletes` |
| `DB_USER` | `fletes` |
| `DB_PASSWORD` | `fletes` |
| `SERVER_PORT` | `8080` |
| `JWT_SECRET` | Clave de desarrollo (en cualquier otro entorno debe cambiarse) |
| `JWT_EXPIRACION_MINUTOS` | `480` |
| `ZONA_HORARIA` | `America/Mexico_City` (vigencias y vencimientos) |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@ufletsa.com.mx` / `Admin123!` |

## Estructura

```
src/main/java/mx/edu/tecnm/fletes/
├── config/  security/  common/  usuario/
├── cliente/  cotizacion/  servicio/  seguimiento/  factura/
└── unidad/  operador/  mantenimiento/  ruta/  tarifa/  reporte/
src/main/resources/
├── application.yml
├── db/migration/          # V1 usuarios … V9 cancelación y facturación
└── db/seed/              # V9_1 datos semilla (solo docker compose)
postman/                     # Colección de pruebas de la API
```

Cada paquete de negocio contiene su controlador, servicio, repositorio, entidad y DTOs.
