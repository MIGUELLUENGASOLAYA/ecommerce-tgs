# Ecommerce TGS

![CI Backend](https://github.com/MIGUELLUENGASOLAYA/ecommerce-tgs/actions/workflows/ci.yml/badge.svg?branch=develop)

Servicio de e-commerce para gestionar **productos, inventario y órdenes**, con login por roles, reportes, búsqueda por criterios, auditoría y reglas de descuento parametrizables.

- **Backend:** Java 21 · Spring Boot · Spring Security (JWT) · Spring Data JPA · PostgreSQL
- **Frontend:** Angular · TypeScript
- **Calidad:** JUnit 5 · Mockito · GitHub Actions (CI)
- **Infraestructura:** Docker Compose (PostgreSQL)

---

## Cumplimiento del enunciado

| Requisito | Cómo se cumple | Dónde verlo |
|---|---|---|
| Servicio en Spring Boot + frontend con Node y TypeScript | Spring Boot (Java 21) y Angular | `backend/`, `frontend/` |
| Gestión de productos, inventarios y órdenes | API REST y pantallas de administración y compra | `/api/productos`, `/api/ordenes` |
| a) Login | JWT firmado con el rol del usuario | `/api/auth/login` |
| b) Creación de usuario | Registro público (CLIENTE) y creación por ADMIN con rol | `/api/auth/registro`, `/api/usuarios` |
| c) Gestión de usuarios | Cambio de rol y activación/desactivación | `/api/usuarios/{id}/rol`, `/estado` |
| d) CRUD | Productos completo; inventario con el producto y ajuste de stock; órdenes de creación y consulta (supuesto 8) | `/api/productos`, `/api/ordenes` |
| e) Reportes i, ii, iii | Productos activos, top 5 más vendidos, top 5 clientes frecuentes | `/api/reportes/*` |
| f) Búsqueda por criterios | Nombre, categoría, rango de precio y estado, combinables | `/api/productos/buscar` |
| g) Auditoría | Creado/modificado por y fecha, automático con JPA Auditing | Columnas `creado_por`, `modificado_por` |
| Descuentos a, b, c | 10 % por rango, 50 % pedido aleatorio, +5 % cliente frecuente | `DescuentoService` y su tabla de reglas |
| Versionamiento (obligatorio) | Git Flow con Pull Requests | Pestaña Pull requests |
| Pruebas unitarias (obligatorio) | JUnit 5, Mockito y prueba parametrizada | `backend/src/test` |
| CI/CD (plus) | CI en cada push y PR; CD publica imágenes en GHCR | Pestaña Actions |
| Contenerización (plus) | Base de datos, backend y frontend en Docker Compose | `docker-compose.yml` |
| Análisis estático (plus) | GitHub CodeQL sobre Java y TypeScript | Pestaña Security |
| Documentación en Markdown (plus) | Este README con diagramas y leyendas | — |
| Entregable: base de datos | Esquema en `database/schema.sql` | `database/` |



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

### Ejecutar todo con Docker

```bash
docker compose up -d --build
```
Levanta PostgreSQL, el backend (http://localhost:8080) y el frontend con Nginx (http://localhost:4200).

**Base de datos:** el esquema se crea automáticamente con JPA al arrancar. Como referencia, el script de la estructura está en `database/schema.sql`.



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

**Leyenda**

| Elemento | Significado |
|---|---|
| Rectángulo | Componente de software (una pieza con una responsabilidad) |
| Recuadro "Backend Spring Boot" | Límite del contenedor: todo lo que está adentro se ejecuta en la misma aplicación |
| Cilindro | Almacenamiento persistente (base de datos) |
| Flecha continua → | Llamada o dependencia: el origen usa al destino |
| Texto sobre la flecha | Protocolo o dato que viaja (REST + JSON, token JWT) |
| Flecha punteada ⇢ | Responsabilidad transversal: atiende a todas las capas (manejo de errores) |
| Usuario | Actor que usa el sistema, con rol ADMIN o CLIENTE |

**Flujo de una petición:** el usuario actúa en Angular → la petición viaja por HTTP con el JWT → el filtro de seguridad valida el token y el rol → el Controller valida el DTO → el Service aplica las reglas de negocio dentro de una transacción → el Repository lee o escribe en PostgreSQL → la respuesta vuelve como DTO. Si algo falla en cualquier capa, el GlobalExceptionHandler la convierte en un código HTTP claro.

**Notación del modelo de datos:** `||` = exactamente uno · `o{` = cero o muchos · `|{` = uno o muchos.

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

### Vista de despliegue (UML, Docker Compose)

```mermaid
flowchart TB
    subgraph PC["«device» Equipo del usuario"]
        NAV["«execution environment»<br/>Navegador web"]
    end
    subgraph HOST["«device» Servidor con Docker"]
        subgraph ENGINE["«execution environment» Docker Engine · Docker Compose"]
            subgraph CFE["«container» ecommerce-frontend · Nginx"]
                A1["«artifact»<br/>Angular compilado (dist/)"]
            end
            subgraph CBE["«container» ecommerce-backend · JRE 21"]
                A2["«artifact»<br/>app.jar (Spring Boot)"]
            end
            subgraph CDB["«container» ecommerce-db · PostgreSQL 16"]
                A3[("«schema» ecommerce<br/>volumen db_data")]
            end
        end
    end
    NAV -- "HTTP :4200" --> CFE
    NAV -- "HTTP · REST + JWT :8080" --> CBE
    CBE -- "JDBC :5432" --> CDB
```

**Leyenda**

| Elemento | Significado |
|---|---|
| «device» | Nodo físico: la máquina del usuario o el servidor |
| «execution environment» | Software que ejecuta otros componentes: el navegador o Docker Engine |
| «container» | Contenedor Docker con su servidor (Nginx, Java o PostgreSQL) |
| «artifact» | Lo que se despliega: el `app.jar` o los archivos compilados de Angular |
| Cilindro | Almacenamiento persistente |
| Caja dentro de caja | "Se ejecuta dentro de" |
| Flecha con texto | Ruta de comunicación, con su protocolo y puerto |

El contenedor de Nginx solo entrega los archivos de Angular; el navegador llama directamente a la API. Dentro de Docker, el backend llega a la base de datos por el nombre del servicio (`db`), y el volumen `db_data` conserva los datos aunque se reinicien los contenedores.

### Pipeline CI/CD

```mermaid
flowchart LR
    D["Desarrollador"] -- "push / Pull Request" --> GH["GitHub"]
    GH --> CI["CI · GitHub Actions<br/>compila y ejecuta pruebas"]
    GH --> CQ["CodeQL<br/>análisis estático"]
    CI -- "si pasa en main" --> CD["CD · GitHub Actions<br/>construye imágenes Docker"]
    CD --> R[("GitHub Container Registry<br/>ghcr.io")]
    R -. "docker pull" .-> S["Cualquier servidor<br/>con Docker"]
```
**Leyenda**

| Elemento | Significado |
|---|---|
| Rectángulo | Actor o etapa del pipeline |
| Cilindro | Registro de imágenes: almacena los artefactos publicados |
| Flecha continua | La etapa siguiente se dispara automáticamente |
| Texto sobre la flecha | Evento o condición ("si pasa en main") |
| Flecha punteada | Paso fuera del pipeline: un servidor descarga la imagen cuando se despliega |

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
| 8 | Las órdenes **no se editan ni se eliminan** una vez registradas | Conservar la trazabilidad contable y la coherencia de inventario y reportes; la anulación con devolución de stock queda como mejora |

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

## Decisiones de diseño

| Decisión | Alternativa considerada | Por qué se eligió |
|---|---|---|
| Monolito modular en capas | Microservicios | El alcance es acotado; un solo servicio bien organizado es más simple de construir, probar y desplegar, y las capas permiten separarlo después si crece |
| PostgreSQL (relacional) | Base NoSQL | Órdenes, inventario y reportes necesitan transacciones y relaciones; los reportes son consultas con `GROUP BY` |
| JWT stateless | Sesiones en servidor | No guarda estado, escala horizontalmente y es el estándar para APIs consumidas por un frontend separado |
| DTOs separados de las entidades | Exponer las entidades | Controla qué entra y qué sale, valida antes del negocio y desacopla la API de la base de datos |
| Descuentos calculados solo en el backend | Calcularlos en el frontend | El servidor es la única fuente de verdad; el cliente no puede manipular el precio |
| `BigDecimal` para dinero | `double` | `double` tiene errores de redondeo |
| Precio congelado en el detalle de la orden | Leer el precio actual del producto | Si el precio cambia, las órdenes pasadas conservan lo que realmente se pagó |
| Borrado lógico | Borrado físico | Conserva el historial que necesitan las órdenes y los reportes |
| Búsqueda con Specifications | Un método por combinación de filtros | Filtros opcionales combinables sin multiplicar métodos |
| Auditoría con JPA Auditing | Registrar a mano en cada servicio | Automática, centralizada y sin repetir código |
| Docker Compose | Instalar cada componente a mano | Cualquier persona levanta todo el sistema con un comando |


## Principios de arquitectura

| Principio | Cómo se aplica |
|---|---|
| Separación de responsabilidades | Cada capa tiene un único propósito: presentación (controller), negocio (service) y datos (repository) |
| Bajo acoplamiento, alta cohesión | Las capas se comunican por interfaces y DTOs; la regla de descuentos vive aislada en `DescuentoService` |
| Fuente única de verdad | El backend calcula descuentos, stock y permisos; el frontend solo muestra los resultados |
| API sin estado (stateless) | No hay sesiones en el servidor: cada petición trae su JWT, lo que facilita escalar horizontalmente |
| Mínimo privilegio | El registro público solo crea clientes; cada endpoint exige el rol mínimo necesario |
| Defensa en profundidad | Validación en el frontend (guards), en el contrato (DTO + Bean Validation) y en la seguridad del backend |
| Fallar rápido (fail fast) | Los datos inválidos se rechazan con 400 antes de llegar a la lógica de negocio o a la base de datos |
| Configuración externalizada | Porcentajes, reglas de cliente frecuente y duración del token se cambian sin recompilar |
| Integridad de datos | Transacciones "todo o nada" y borrado lógico para no perder el historial |

## Patrones aplicados

| Patrón | Dónde | Para qué |
|---|---|---|
| Arquitectura en capas | controller → service → repository | Organizar responsabilidades |
| Repository | Spring Data JPA | Aislar el acceso a datos |
| DTO | `dto/` (records) | Contrato de la API independiente de las entidades |
| Inyección de dependencias | Constructores (`@RequiredArgsConstructor`) | Bajo acoplamiento y pruebas con mocks |
| Builder | Entidades con Lombok | Crear objetos de forma legible |
| Specification | `ProductoSpecifications` | Filtros de búsqueda combinables |
| Observer | Auditoría JPA (`AuditingEntityListener`), eventos e interceptor en Angular | Reaccionar a cambios sin acoplar el código |
| Chain of Responsibility | `SecurityFilterChain` | Cada filtro de seguridad procesa la petición en cadena |
| Controller Advice | `GlobalExceptionHandler` | Manejo centralizado de errores |
| Strategy (parametrización) | `DescuentoService` con porcentajes configurables | Cambiar reglas de negocio sin tocar el código |
| Soft Delete | Productos y usuarios (`activo`) | Conservar historial para órdenes y reportes |

## Buenas prácticas

- **SOLID:** responsabilidad única por clase (S) y dependencia de abstracciones (D).
- **Contratos explícitos:** DTOs con validaciones declarativas (`@NotBlank`, `@DecimalMin`, `@Email`).
- **Dinero con `BigDecimal`** y redondeo `HALF_UP`, nunca `double`.
- **Códigos HTTP semánticos:** 200, 201, 204, 400, 401, 403, 404 y 409, con mensajes claros.
- **Seguridad:** contraseñas con BCrypt, JWT firmado, mensaje genérico en el login, el cliente de la orden se toma del token.
- **Pruebas unitarias** de las reglas de negocio, incluidos valores límite y pruebas parametrizadas.
- **Integración continua:** cada push y Pull Request compila y ejecuta las pruebas.
- **Git Flow** con ramas por funcionalidad, Pull Requests y commits convencionales (`feat`, `test`, `docs`, `ci`, `chore`).
- **Documentación como código:** diagramas en Mermaid versionados junto al proyecto.

## Atributos de calidad (ISO/IEC 25010)

| Atributo | Cómo lo atiende la arquitectura |
|---|---|
| Seguridad | JWT, roles, BCrypt, validación de entradas y auditoría |
| Mantenibilidad | Capas, bajo acoplamiento, configuración externalizada y pruebas |
| Fiabilidad | Transacciones, validación de stock y manejo centralizado de errores |
| Capacidad de prueba | Lógica de negocio aislada y probada sin base de datos |
| Portabilidad | Base de datos en Docker y CI en un entorno limpio |
| Escalabilidad | API stateless, preparada para varias instancias |

## Pruebas y CI

- **Pruebas unitarias** con JUnit 5, Mockito y AssertJ:
  - `DescuentoServiceTest`: 13 casos, incluida una prueba **parametrizada** con la tabla completa de reglas, valores límite del rango y redondeo.
  - `ProductoServiceTest`: creación con inventario, recurso inexistente y borrado lógico.
- **CI con GitHub Actions:** en cada push y Pull Request se compila el backend y se ejecutan las pruebas contra un PostgreSQL temporal.
- **Análisis estático:** GitHub CodeQL (code scanning) sobre Java y TypeScript.
- **Entrega continua (CD):** cuando el CI termina con éxito en `main`, GitHub Actions construye las imágenes Docker del backend y del frontend y las publica en GitHub Container Registry (`ghcr.io`), versionadas con el commit y listas para desplegar.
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
- Despliegue continuo a un entorno en la nube a partir de las imágenes publicadas.
- Pruebas de integración y end-to-end, y análisis estático con SonarQube.