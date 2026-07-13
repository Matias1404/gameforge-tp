# GameForge Studios — TP Final de Arquitectura

Backend orientado a microservicios para el estudio de videojuegos "GameForge Studios": gestión de juegos, niveles y personal, con reportes de participación.

**Stack:** Java 21 · Spring Boot 3.5.3 · Spring Cloud OpenFeign · Apache Derby (embebida) · Hibernate/JPA · Spring Security + JWT

---

## Arquitectura

Dos microservicios independientes, cada uno con **su propia base de datos**:

| Servicio | Puerto | Base de datos | Es dueño de |
|---|---|---|---|
| `staff-service` | 8082 | `staffdb` | `Persona` |
| `game-service` | 8081 | `gamedb` | `Juego`, `Nivel`, `NivelDisenador` |

Se comunican por HTTP mediante **FeignClient**, en las dos direcciones:

- **game → staff:** valida que el director, el tester y los diseñadores existan antes de guardar.
- **staff → game:** pide los conteos crudos para armar los reportes.

Las bases de datos Derby se crean automáticamente en `~/finalarqui2026-dbs/` (fuera del proyecto).

---

## Cómo levantarlo

### Requisitos
- **JDK 21** (el `pom.xml` apunta a esa versión)
- No hace falta instalar Maven: se usa el wrapper (`mvnw`)

### Pasos

**1. (Opcional) Borrar las bases para ver la carga inicial desde cero**

Con los servicios apagados, borrar la carpeta `~/finalarqui2026-dbs` (en Windows: `C:\Users\<usuario>\finalarqui2026-dbs`).

La carga por CSV es **idempotente**: si las bases ya tienen datos, no se vuelve a ejecutar. Borrarlas es la única forma de ver la siembra inicial.

**2. Levantar `staff-service` (primero)**

```bash
cd staff-service
./mvnw spring-boot:run
```

En el log debe aparecer:
```
Carga inicial: 6 personas cargadas desde data/personas.csv
Started StaffServiceApplication
```

**3. Levantar `game-service` (después)**

```bash
cd game-service
./mvnw spring-boot:run
```

En el log debe aparecer:
```
Carga inicial: 4 juegos cargados
Carga inicial: 7 niveles cargados
Started GameServiceApplication
```

> **El orden importa (solo con las bases vacías).** Los CSV de juegos y niveles referencian a las personas **por email**, y game-service necesita preguntarle a staff-service qué id le corresponde a cada uno. Si staff-service no está levantado, la carga inicial falla —lo loguea y sigue—, pero game-service arranca igual: los endpoints funcionan, simplemente no hay datos de ejemplo.

> **Derby embebida admite una sola JVM por base.** Si un servicio quedó corriendo de una prueba anterior, el nuevo falla con `ERROR XSDB6: Another instance of Derby may have already booted the database`. Hay que bajar el proceso anterior.

---

## Probar los endpoints (Postman)

1. Importar `postman/GameForge.postman_collection.json` en Postman.
2. Click derecho sobre la colección → **Run collection**.

La colección tiene **36 requests con 62 tests automáticos**. Verifica status codes *y valores concretos* (por ejemplo, que Martín Paredes sume exactamente 30 desafíos revisados).

El **login va primero** y guarda el token en una variable de colección; el resto de los requests lo heredan automáticamente. Si se ejecutan requests sueltos, hay que correr el login antes.

**Credenciales:** `admin` / `admin123`

---

## Endpoints

### Autenticación — `staff-service`
| Método | Ruta | Protegido |
|---|---|---|
| POST | `/api/auth/login` | No |

### ABM
| Método | Ruta | Servicio | Protegido |
|---|---|---|---|
| GET | `/api/personas`, `/api/personas/{id}`, `/api/personas/buscar?email=` | staff | No |
| POST / PUT / DELETE | `/api/personas` | staff | **Sí** |
| GET | `/api/juegos`, `/api/juegos/{id}` | game | No |
| POST / PUT / DELETE | `/api/juegos` | game | **Sí** |
| GET | `/api/niveles`, `/api/niveles/{id}`, `/api/niveles?juegoId=` | game | No |
| POST / PUT / DELETE | `/api/niveles` | game | **Sí** |

### Reportes de personal — `staff-service` (todos protegidos)
| Ruta | Qué responde |
|---|---|
| `GET /api/reportes/juegos-dirigidos?anio=2023` | Cuántos juegos dirigió cada persona en ese año |
| `GET /api/reportes/desafios-revisados?anio=2023` | Cuántos desafíos revisó cada persona (como tester) en ese año |
| `GET /api/reportes/juegos-como-disenador` | En cuántos juegos participó cada persona como diseñador de nivel |

Devuelven nombre, apellido y email junto al número. `game-service` expone los mismos reportes en `/api/reportes/**` pero con **ids pelados**: es la API interna que consume staff-service.

---

## Decisiones de diseño

### 1. Una sola entidad `Persona`; los roles son relaciones

La consigna dice que *"la misma persona puede actuar como diseñador de un nivel, tester de otro, o director de un juego"*. Por eso **no** existen las entidades `Director`, `Disenador` ni `Tester`: serían la misma persona duplicada tres veces, con tres emails distintos.

En rol es la relación entre esa persona y un juego o un nivel concreto.

### 2. Las relaciones que cruzan servicios son IDs sueltos, sin foreign key

`Juego.directorId`, `Nivel.testerId` y `NivelDisenador.disenadorId` son columnas `BIGINT` comunes, **sin FK**. `PERSONA` vive en `staffdb` y una foreign key no puede cruzar dos bases de datos.

**El costo:** la base ya no garantiza que esos ids apunten a alguien real. Sin validación, un `POST /api/juegos` con `directorId: 999` devolvería **201** y guardaría un juego con un director inexistente.

**La solución:** esa garantía se reemplaza con una llamada HTTP (Feign) a staff-service antes de guardar. Si la persona no existe → **409**. Está cubierto en la colección de Postman.

Dentro de un mismo servicio, en cambio, las relaciones JPA **sí** son reales: `Nivel → Juego` es un `@ManyToOne` con FK de verdad, porque ambas viven en `gamedb`.

### 3. "No existe" ≠ "no pude averiguar si existe"

Si staff-service está **caído**, game-service responde **503 Service Unavailable**, no 409.

### 4. Los CSV referencian personas por **email**, no por id

Los ids los genera Derby en tiempo de ejecución; los CSV los escribe un humano de antemano. Hardcodear `directorId,1` funciona la primera vez y se rompe apenas reordenás una fila, agregás una persona, o borrás y recargás (las secuencias `identity` de Derby **no se reinician**).

El email es la **clave natural**: estable, única, elegida por un humano. La carga resuelve email → id en tiempo de ejecución, preguntándole a staff-service.

las referencias **internas** usan el id, las **externas**  usan la clave natural.

### 5. Los reportes los expone `staff-service`

Son *"reportes de personal"*: hablan de personas. staff-service es el dueño de `Persona`, así que ya tiene los nombres y emails; solo le faltan los números, y se los pide a game-service.

### 6. Seguridad: qué se protege y qué no

La consigna pide segurizar *"(algunos de) los endpoints"*.

- **Protegidos:** las escrituras (POST/PUT/DELETE) y los **reportes de personal** (aunque sean GET: exponen datos del personal).
- **Públicos:** el login y las consultas (GET).

**Por qué los GET son públicos:** las llamadas *entre* microservicios son todas GET. Si estuvieran protegidas, staff-service tendría que propagar el token del usuario a través de Feign para poder armar un reporte. Y más grave: la **carga inicial por CSV corre al arrancar**, cuando no hay ningún usuario logueado ni token que propagar — se rompería.

### 7. JWT: un solo emisor, todos validan

`staff-service` es el único que emite tokens; ambos servicios los **validan** con el mismo secreto compartido (HMAC).

La propiedad clave: **game-service puede verificar un token emitido por staff-service sin llamar a nadie.** No consulta un almacén de sesiones ni le pregunta a staff. Le alcanza con recalcular la firma.

El JWT está **firmado, no encriptado**: su contenido se lee sin ningún secreto (es Base64). 

> **Limitación conocida:** lo correcto en un sistema real sería un `auth-service` dedicado, para que la autenticación no cuelgue de un servicio de negocio. Se puso en staff-service por simplicidad. El diseño lo soporta igual: a game-service **le da igual quién emitió el token**, solo necesita el secreto para validarlo.

---

## Estructura del proyecto

```
finalarqui2026/
├── staff-service/          # Puerto 8082 — dueño de Persona
│   └── src/main/
│       ├── java/com/gameforge/staff_service/
│       │   ├── client/         # FeignClient hacia game-service (reportes)
│       │   ├── config/         # Carga inicial por CSV
│       │   ├── controller/     # Persona, Reportes, Auth
│       │   ├── dto/
│       │   ├── exception/      # Excepciones de negocio + handler global
│       │   ├── mapper/
│       │   ├── model/          # Persona
│       │   ├── repository/
│       │   ├── security/       # JWT: emisión y validación
│       │   └── service/
│       └── resources/
│           ├── application.properties
│           └── data/personas.csv
│
├── game-service/           # Puerto 8081 — dueño de Juego y Nivel
│   └── src/main/
│       ├── java/com/gameforge/game_service/
│       │   ├── client/         # FeignClient hacia staff-service (validación)
│       │   ├── config/         # Carga CSV + ErrorDecoder de Feign
│       │   ├── controller/     # Juego, Nivel, Reportes (API interna)
│       │   ├── dto/
│       │   ├── exception/
│       │   ├── mapper/
│       │   ├── model/          # Juego, Nivel, NivelDisenador
│       │   ├── repository/     # Incluye las consultas JPQL de los reportes
│       │   ├── security/       # JWT: solo validación
│       │   └── service/
│       └── resources/
│           ├── application.properties
│           └── data/juegos.csv, niveles.csv
│
└── postman/
    └── GameForge.postman_collection.json
```
