# Ecommerce TGS

![CI Backend](https://github.com/MIGUELLUENGASOLAYA/ecommerce-tgs/actions/workflows/ci.yml/badge.svg?branch=develop)

Servicio de e-commerce para gestionar **productos, inventario y órdenes**, con login por roles, reportes, búsqueda por criterios, auditoría y reglas de descuento parametrizables.

- **Backend:** Java 21 · Spring Boot · Spring Security (JWT) · Spring Data JPA · PostgreSQL
- **Frontend:** Angular · TypeScript
- **Calidad:** JUnit 5 · Mockito · GitHub Actions (CI)
- **Infraestructura:** Docker Compose (PostgreSQL)

---

## Cómo ejecutarlo

**Requisitos:** Java 21, Node.js 20+, Docker Desktop.

```bash
# 1. Base de datos
docker compose up -d

# 2. Backend (http://localhost:8080)
cd backend
./mvnw spring-boot:run          # en Windows: mvnw.cmd spring-boot:run

# 3. Frontend (http://localhost:4200)
cd frontend
npm install
npm start
```

Al arrancar, el sistema crea automáticamente:

| Dato inicial | Valor |
|---|---|
| Usuario administrador | `admin@tgs.com` / `Admin1234` |
| Rango de descuento | Desde el día anterior hasta 30 días después |

Los clientes se registran desde la pantalla de login.

---

## Arquitectura

Arquitectura en capas, con un frontend desacoplado que consume una API REST protegida con JWT.

```mermaid
flowchart LR
    U["Usuario<br/>ADMIN / CLIENTE"] --> F["Frontend Angular<br/>localhost:4200"]
    F -- "REST + JSON<br/>Authorization: Bearer JWT" --> S
    subgraph API["Backend Spring Boot · localhost:8080"]
        direction TB
        S["SecurityFilterChain<br/>valida JWT y rol"] --> C["Controllers<br/>reciben y validan (DTO)"]
        C --> SV["Services<br/>reglas de negocio y transacciones"]
        SV --> R["Repositories<br/>Spring Data JPA"]
        EH["GlobalExceptionHandler<br/>400 · 401 · 403 · 404 · 409"] -.-> C
    end
    R --> DB[("PostgreSQL 16<br/>Docker")]
```

### Modelo de datos

```mermaid
erDiagram
    USUARIOS ||--o{ ORDENES : realiza
    ORDENES ||--|{ DETALLES_ORDEN : contiene
    PRODUCTOS ||--o{ DETALLES_ORDEN : "se vende en"
    PRODUCTOS ||--|| INVENTARIOS : tiene
    CONFIG_DESCUENTO {
        timestamp fecha_inicio
        timestamp fecha_fin
        boolean activo
    }
```

### Estructura del backend

```
com.tgs.ecommerce
 ├── config       → seguridad (JWT, roles, CORS), auditoría y datos iniciales
 ├── controller   → endpoints REST
 ├── dto          → contratos de entrada y salida (records con validaciones)
 ├── entity       → entidades JPA
 ├── exception    → manejo centralizado de errores
 ├── repository   → acceso a datos (Spring Data JPA, consultas JPQL, Specifications)
 └── service      → lógica de negocio (incluye DescuentoService)
```

---

## Reglas de descuento y supuestos

El enunciado deja varios puntos abiertos. Estas son las decisiones tomadas, todas **parametrizables** en `application.properties`:

| # | Supuesto | Justificación |
|---|---|---|
| 1 | Fuera del rango de fechas **no aplica ningún descuento** | El enunciado indica que *"los descuentos solo aplicarán si la orden queda registrada dentro del rango"* |
| 2 | Dentro del rango: **10 %** | Regla (a) |
| 3 | El pedido aleatorio da **50 % en lugar del 10 %** (lo reemplaza, no se suma) | Evita un 60 % acumulado; el 50 % es el beneficio propio del pedido aleatorio |
| 4 | Cliente frecuente: **+5 % adicional** que se suma | Regla (c), "adicional" |
| 5 | Cliente frecuente = **3 o más órdenes previas** | El enunciado no lo define; queda configurable |
| 6 | El **rango de fechas** se guarda en base de datos (`config_descuento`) | "Parametrizado" |
| 7 | Pedido aleatorio: el sistema elige **N productos activos con stock**, 1 unidad de cada uno | El enunciado no define el mecanismo |

| ¿En rango? | ¿Aleatorio? | ¿Frecuente? | Descuento |
|---|---|---|---|
| No | — | — | **0 %** |
| Sí | No | No | **10 %** |
| Sí | No | Sí | **15 %** |
| Sí | Sí | No | **50 %** |
| Sí | Sí | Sí | **55 %** |

```properties
app.descuentos.rango=10
app.descuentos.aleatorio=50
app.descuentos.cliente-frecuente=5
app.descuentos.minimo-ordenes-frecuente=3
```

---

## Seguridad

- Contraseñas cifradas con **BCrypt**.
- **JWT firmado (HS256)** con el rol en el token, válido por 120 minutos. API *stateless*.
- El registro público siempre crea **CLIENTES**; solo un ADMIN puede crear otros administradores.
- El cliente de una orden se toma **del token**, nunca del body.
- Mensaje genérico en el login para evitar la enumeración de usuarios.

| Recurso | Acceso |
|---|---|
| `POST /api/auth/registro`, `POST /api/auth/login` | Público |
| `GET /api/productos/**` (catálogo y búsqueda) | Público |
| Crear, editar y desactivar productos | ADMIN |
| `/api/usuarios/**` | ADMIN |
| `GET /api/ordenes` (todas) y `/api/reportes/**` | ADMIN |
| Crear órdenes y `GET /api/ordenes/mias` | Usuario autenticado |

---

## Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/registro` | Registro de cliente |
| POST | `/api/auth/login` | Login, devuelve el JWT |
| GET | `/api/productos` | Lista de productos |
| GET | `/api/productos/buscar?nombre=&categoria=&precioMin=&precioMax=&activo=` | Búsqueda por criterios combinables |
| POST · PUT · DELETE | `/api/productos/{id}` | CRUD (DELETE = borrado lógico) |
| PATCH | `/api/productos/{id}/stock` | Ajuste de inventario |
| GET · POST | `/api/usuarios` | Gestión de usuarios |
| PATCH | `/api/usuarios/{id}/rol` · `/api/usuarios/{id}/estado` | Cambio de rol / activar o desactivar |
| POST | `/api/ordenes` | Crear orden (valida stock y aplica descuentos) |
| POST | `/api/ordenes/aleatoria?productos=N` | Pedido aleatorio |
| GET | `/api/ordenes/mias` · `/api/ordenes` | Órdenes del usuario / todas |
| GET | `/api/reportes/productos-activos` | Reporte de productos activos |
| GET | `/api/reportes/top-vendidos` | Top 5 de productos más vendidos |
| GET | `/api/reportes/top-clientes` | Top 5 de clientes frecuentes |

La colección de Postman está en la carpeta `postman/`. Para usarla: importarla en Postman y ejecutarla completa con el **Runner** (Run collection). Los logins guardan el token automáticamente y las peticiones que crean recursos guardan su `id` en variables de la colección.

---

## Auditoría

Implementada con **JPA Auditing**. Las tablas de productos, inventarios, usuarios, órdenes y configuración registran automáticamente `creado_por`, `fecha_creacion`, `modificado_por` y `fecha_modificacion`. El usuario se toma del JWT de la petición (o `sistema` en procesos internos).

---

## Patrones y principios aplicados

| Patrón / principio | Dónde |
|---|---|
| Arquitectura en capas | controller → service → repository |
| Repository | Spring Data JPA |
| DTO | Contratos de la API separados de las entidades |
| Inyección de dependencias | Constructores (`@RequiredArgsConstructor`) |
| Builder | Creación de entidades con Lombok |
| Specification | Búsqueda con filtros combinables |
| Observer | Auditoría (`AuditingEntityListener`) e interceptor/eventos en Angular |
| Manejo centralizado de errores | `@RestControllerAdvice` |
| SOLID (S, D) | `DescuentoService` aislado y sin dependencias de infraestructura |
| Borrado lógico | Productos y usuarios se desactivan, no se eliminan |
| Transacciones (todo o nada) | Creación de órdenes y descuento de inventario |

---

## Pruebas y CI

- **Pruebas unitarias** con JUnit 5, Mockito y AssertJ:
  - `DescuentoServiceTest`: 13 casos, incluida una prueba **parametrizada** con la tabla completa de reglas, valores límite del rango y redondeo.
  - `ProductoServiceTest`: creación con inventario, recurso inexistente y borrado lógico.
- **CI con GitHub Actions:** en cada push y Pull Request se compila el backend y se ejecutan las pruebas contra un PostgreSQL temporal.

```bash
cd backend
./mvnw test
```

---

## Versionamiento

Se usó **Git Flow**: `main` (entregable), `develop` (integración) y una rama `feature/*` por funcionalidad, integradas mediante **Pull Requests** con validación de CI. Commits con prefijos convencionales (`feat`, `test`, `chore`, `ci`).

---

## Mejoras futuras

- Mover el secreto del JWT a variables de entorno o a un gestor de secretos.
- Endpoint y pantalla para que el ADMIN administre el rango de descuento.
- Reactivación de productos dados de baja.
- Paginación en listados y reportes.
- Dockerfile para backend y frontend (despliegue completo con Docker Compose).
- Pruebas de integración y end-to-end, y análisis estático con SonarQube.