# Project Specification — Sistema de Alquiler de Vehículos e Inmuebles

> Documento de referencia para Claude Code. Contiene toda la información necesaria para entender,
> generar y mantener el código del proyecto sin requerir aclaraciones adicionales.

---

## 1. Visión general

Sistema de gestión de alquileres duales (vehículos e inmuebles) para una empresa que administra
ambos rubros desde una única plataforma. Cuatro desarrolladores trabajan en paralelo, divididos
por microservicio. El sistema no es público: solo acceden empleados internos (agentes, admins)
a través de un frontend Angular que se autentica via Keycloak.

### Dominios de negocio

| Dominio | Descripción |
|---|---|
| Vehículos | Registro de flota, categorías, alquiler por días, contratos, mantenimientos |
| Inmuebles | Registro de propiedades, arrendamientos mensuales, cuotas, inspecciones |
| Clientes | Personas que alquilan vehículos o arriendan inmuebles (entidad compartida) |
| Pagos | Cobros de ambos dominios, recibos, devoluciones |
| Usuarios | Empleados del negocio con roles y permisos (autenticados por Keycloak) |

---

## 2. Stack tecnológico completo

### 2.1 Backend — microservicios

| Componente | Tecnología | Versión |
|---|---|---|
| Lenguaje | Java (OpenJDK) | 21 LTS |
| Framework | Quarkus | 3.8.5 LTS |
| Persistencia | Hibernate ORM con Panache | Incluido en Quarkus |
| Base de datos | PostgreSQL | 15+ (puerto 5433) |
| Gestión de dependencias | Maven | 3.9.x |
| Autenticación / Autorización | Keycloak (OIDC) | 24.x |
| Documentación API | SmallRye OpenAPI + Swagger UI | Incluido en Quarkus |
| Serialización JSON | Jackson | Incluido en Quarkus |
| REST Client (inter-servicio) | Quarkus REST Client Reactive | Incluido en Quarkus |
| Lombok | Lombok | 1.18.x |
| Mensajería asíncrona | RabbitMQ + SmallRye Reactive Messaging | 3.x |
| Validación | Hibernate Validator (Bean Validation 3.0) | Incluido en Quarkus |
| Testing | JUnit 5 + RestAssured + Mockito | Incluido en Quarkus |
| Contenedores de test | Testcontainers | 1.19.x |

### 2.2 Frontend

| Componente | Tecnología | Versión |
|---|---|---|
| Framework | Angular | 21 |
| Lenguaje | TypeScript | 5.x |
| UI Components | Angular Material | 21.x |
| Estado global | NgRx | 18.x |
| HTTP Client | Angular HttpClient + Interceptors | Incluido en Angular |
| Auth OIDC | keycloak-js + keycloak-angular | 24.x / 19.x |
| Formularios | Angular Reactive Forms | Incluido en Angular |
| Gráficos / Dashboard | Chart.js + ng2-charts | 4.x |
| Estilos | SCSS | — |
| Linter | ESLint + Prettier | — |
| Testing | Jasmine + Karma | Incluido en Angular |

### 2.3 Infraestructura y DevOps

| Componente | Tecnología | Versión |
|---|---|---|
| Contenedores | Docker | 25.x |
| Orquestación local | Docker Compose | 2.x |
| API Gateway | Traefik | 3.x |
| Broker de mensajes | RabbitMQ | 3.13-management |
| Identity Provider | Keycloak | 24.x |
| Almacenamiento de archivos | MinIO (S3-compatible) | RELEASE.2024 |
| Base de datos | PostgreSQL | 15 |
| Administrador DB | pgAdmin | 4.x |

---

## 3. Arquitectura de microservicios

```
┌─────────────────────────────────────────────────────────────┐
│                    Angular 21 (SPA)                         │
│         keycloak-js · NgRx · Angular Material               │
└─────────────────────┬───────────────────────────────────────┘
                      │ HTTPS + JWT
┌─────────────────────▼───────────────────────────────────────┐
│                  Traefik (API Gateway)                      │
│         Rate limit · JWT validation · Routing               │
└──┬────────┬─────────┬──────────┬──────────┬────────────────┘
   │        │         │          │          │
   ▼        ▼         ▼          ▼          ▼
 ms-auth  ms-cli   ms-veh    ms-inm    ms-pagos
          entes    iculos    uebles
           │        │          │          │
           ▼        ▼          ▼          ▼
          DB       DB         DB         DB
        clientes  vehiculos inmuebles   pagos

        ms-alquileres-v     ms-arrendamientos
              │                    │
              ▼                    ▼
            DB alq-v            DB arrend

                    ┌─────────────┐
                    │  RabbitMQ   │  ← bus de eventos asíncrono
                    └──────┬──────┘
                           │
              ┌────────────┼────────────┐
              ▼            ▼            ▼
        ms-notif      ms-audit      ms-config
```

### 3.1 Listado de microservicios

| Servicio | Puerto local | Base de datos | Responsabilidad |
|---|---|---|---|
| `ms-auth` | 8081 | `db_auth` | Sincroniza usuarios de Keycloak, roles, permisos, sesiones |
| `ms-clientes` | 8082 | `db_clientes` | CRUD clientes, documentos, historial de estado |
| `ms-vehiculos` | 8083 | `db_vehiculos` | CRUD vehículos, categorías, imágenes, mantenimientos |
| `ms-alquileres-v` | 8084 | `db_alquileres_v` | Reservas, contratos y cargos de alquiler de vehículo |
| `ms-inmuebles` | 8085 | `db_inmuebles` | CRUD inmuebles, tipos, imágenes, características, mantenimientos |
| `ms-arrendamientos` | 8086 | `db_arrendamientos` | Contratos, cuotas, cargos e inspecciones de inmueble |
| `ms-pagos` | 8087 | `db_pagos` | Registro de pagos y recibos para ambos dominios |
| `ms-notificaciones` | 8088 | `db_notif` | Consumidor de eventos, dispara email/SMS |
| `ms-auditoria` | 8089 | `db_audit` | Consumidor de eventos, persiste trazabilidad |
| `ms-config` | 8090 | `db_config` | Parámetros de negocio (moneda, mora, prefijos) |

---

## 4. Estructura de carpetas

### 4.1 Monorepo raíz

```
rental-system/
├── docker-compose.yml
├── docker-compose.override.yml       # overrides locales (puertos, volumes)
├── .env.example
├── README.md
├── docs/
│   ├── database-spec.md              # especificación de BD (ya generado)
│   ├── project-spec.md              # este archivo
│   └── api-contracts/               # OpenAPI YAMLs por servicio
├── infrastructure/
│   ├── keycloak/
│   │   ├── realm-export.json        # realm preconfigurado
│   │   └── Dockerfile
│   ├── traefik/
│   │   ├── traefik.yml
│   │   └── dynamic.yml
│   ├── rabbitmq/
│   │   └── rabbitmq.conf
│   └── postgres/
│       └── init-databases.sql       # crea todas las DBs al iniciar
├── backend/
│   ├── ms-auth/
│   ├── ms-clientes/
│   ├── ms-vehiculos/
│   ├── ms-alquileres-v/
│   ├── ms-inmuebles/
│   ├── ms-arrendamientos/
│   ├── ms-pagos/
│   ├── ms-notificaciones/
│   ├── ms-auditoria/
│   └── ms-config/
└── frontend/
    └── rental-web/
```

### 4.2 Estructura interna de cada microservicio Quarkus

```
ms-{nombre}/
├── pom.xml
├── Dockerfile
├── src/
│   ├── main/
│   │   ├── java/com/rental/{nombre}/
│   │   │   ├── config/              # Configuración del módulo (@ApplicationScoped)
│   │   │   ├── domain/
│   │   │   │   ├── entity/          # Entidades JPA (@Entity + PanacheEntityBase)
│   │   │   │   ├── enums/           # Enums del dominio
│   │   │   │   └── event/           # POJOs de eventos para RabbitMQ
│   │   │   ├── repository/          # @ApplicationScoped + PanacheRepository<E, UUID>
│   │   │   ├── service/             # Lógica de negocio (@ApplicationScoped)
│   │   │   ├── resource/            # REST endpoints (@Path, @GET/@POST etc.)
│   │   │   ├── dto/
│   │   │   │   ├── request/         # DTOs de entrada (validados con Bean Validation)
│   │   │   │   └── response/        # DTOs de salida
│   │   │   ├── mapper/              # Conversión Entity ↔ DTO (manual o MapStruct)
│   │   │   ├── messaging/
│   │   │   │   ├── producer/        # Publicadores de eventos RabbitMQ
│   │   │   │   └── consumer/        # Consumidores de eventos RabbitMQ
│   │   │   ├── exception/
│   │   │   │   ├── BusinessException.java
│   │   │   │   └── GlobalExceptionMapper.java  # @Provider ExceptionMapper
│   │   │   └── security/            # Filtros y helpers de Keycloak
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/migration/        # Scripts Flyway (V1__init.sql, V2__...) (opcional)
│   └── test/
│       └── java/com/rental/{nombre}/
│           ├── resource/            # @QuarkusTest tests de endpoints
│           └── service/             # Tests unitarios de servicio
```

### 4.3 Estructura del frontend Angular

```
rental-web/
├── angular.json
├── package.json
├── tsconfig.json
├── src/
│   ├── main.ts
│   ├── app/
│   │   ├── app.config.ts            # provideRouter, provideHttpClient, provideStore
│   │   ├── app.routes.ts            # rutas raíz con lazy loading
│   │   ├── core/
│   │   │   ├── auth/
│   │   │   │   ├── keycloak.service.ts
│   │   │   │   ├── auth.guard.ts
│   │   │   │   └── auth.interceptor.ts   # adjunta JWT a cada request
│   │   │   ├── http/
│   │   │   │   └── api-error.interceptor.ts
│   │   │   ├── models/              # interfaces TypeScript de dominio
│   │   │   └── services/            # servicios HTTP por microservicio
│   │   ├── shared/
│   │   │   ├── components/          # componentes reutilizables (tablas, modales, badges)
│   │   │   ├── pipes/
│   │   │   └── directives/
│   │   └── features/
│   │       ├── dashboard/
│   │       ├── clientes/
│   │       ├── vehiculos/
│   │       ├── alquileres/
│   │       ├── inmuebles/
│   │       ├── arrendamientos/
│   │       ├── pagos/
│   │       └── configuracion/
│   ├── environments/
│   │   ├── environment.ts           # dev
│   │   └── environment.prod.ts
│   └── assets/
```

---

## 5. Configuración base de cada microservicio

### 5.1 `pom.xml` — dependencias Quarkus estándar

```xml
<properties>
  <quarkus.platform.version>3.8.5</quarkus.platform.version>
  <maven.compiler.release>21</maven.compiler.release>
</properties>

<dependencies>
  <!-- REST -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-rest-jackson</artifactId>
  </dependency>

  <!-- Persistencia -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-hibernate-orm-panache</artifactId>
  </dependency>
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-jdbc-postgresql</artifactId>
  </dependency>

  <!-- Seguridad con Keycloak -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-oidc</artifactId>
  </dependency>
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-keycloak-authorization</artifactId>
  </dependency>

  <!-- Validación -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-hibernate-validator</artifactId>
  </dependency>

  <!-- OpenAPI / Swagger UI -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-smallrye-openapi</artifactId>
  </dependency>

  <!-- Mensajería RabbitMQ -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-smallrye-reactive-messaging-rabbitmq</artifactId>
  </dependency>

  <!-- REST Client (llamadas entre microservicios) -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-rest-client-reactive-jackson</artifactId>
  </dependency>

  <!-- Lombok -->
  <dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.32</version>
    <scope>provided</scope>
  </dependency>

  <!-- Health checks -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-smallrye-health</artifactId>
  </dependency>

  <!-- Testing -->
  <dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-junit5</artifactId>
    <scope>test</scope>
  </dependency>
  <dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>rest-assured</artifactId>
    <scope>test</scope>
  </dependency>
</dependencies>
```

### 5.2 `application.properties` — plantilla base

```properties
# ── Aplicación ────────────────────────────────────────────────
quarkus.application.name=ms-{nombre}
quarkus.http.port=808X

# ── Base de datos ─────────────────────────────────────────────
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=${DB_USER:postgres}
quarkus.datasource.password=${DB_PASSWORD:postgres}
quarkus.datasource.jdbc.url=jdbc:postgresql://${DB_HOST:localhost}:5433/${DB_NAME:db_{nombre}}

quarkus.hibernate-orm.database.generation=validate
quarkus.hibernate-orm.log.sql=false

# ── Keycloak / OIDC ───────────────────────────────────────────
quarkus.oidc.auth-server-url=${KEYCLOAK_URL:http://localhost:8080}/realms/${KEYCLOAK_REALM:alquileres}
quarkus.oidc.client-id=${KEYCLOAK_CLIENT_ID:ms-{nombre}}
quarkus.oidc.credentials.secret=${KEYCLOAK_CLIENT_SECRET:secret}
quarkus.oidc.token.verify-access-token-with-user-info=true

# Roles mapeados desde Keycloak
quarkus.keycloak.policy-enforcer.enable=false
quarkus.http.auth.permission.authenticated.paths=/*
quarkus.http.auth.permission.authenticated.policy=authenticated

# ── RabbitMQ ──────────────────────────────────────────────────
rabbitmq-host=${RABBITMQ_HOST:localhost}
rabbitmq-port=${RABBITMQ_PORT:5672}
rabbitmq-username=${RABBITMQ_USER:guest}
rabbitmq-password=${RABBITMQ_PASSWORD:guest}

# ── OpenAPI ───────────────────────────────────────────────────
quarkus.swagger-ui.always-include=true
quarkus.swagger-ui.path=/swagger-ui
mp.openapi.extensions.smallrye.info.title=API ${quarkus.application.name}
mp.openapi.extensions.smallrye.info.version=1.0.0

# ── Health ────────────────────────────────────────────────────
quarkus.smallrye-health.root-path=/health

# ── CORS ──────────────────────────────────────────────────────
quarkus.http.cors=true
quarkus.http.cors.origins=${CORS_ORIGINS:http://localhost:4200}
quarkus.http.cors.headers=accept,authorization,content-type
quarkus.http.cors.methods=GET,POST,PUT,PATCH,DELETE,OPTIONS

# ── Logging ───────────────────────────────────────────────────
quarkus.log.level=INFO
quarkus.log.category."com.rental".level=DEBUG
```

---

## 6. Convenciones de código

### 6.1 Entidades JPA (Panache — patrón Repository)

```java
// Todas las entidades siguen este patrón
@Entity
@Table(name = "vehiculos")
@Data                         // Lombok
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehiculo extends PanacheEntityBase {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaVehiculo categoria;

    @Column(nullable = false, length = 20, unique = true)
    private String placa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoVehiculo estado = EstadoVehiculo.DISPONIBLE;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }
}
```

### 6.2 Repositorios

```java
@ApplicationScoped
public class VehiculoRepository implements PanacheRepositoryBase<Vehiculo, UUID> {

    public List<Vehiculo> findByEstado(EstadoVehiculo estado) {
        return find("estado = ?1 AND activo = true", estado).list();
    }

    public Optional<Vehiculo> findByPlaca(String placa) {
        return find("placa", placa).firstResultOptional();
    }

    public boolean isDisponibleEnFechas(UUID vehiculoId, LocalDate inicio, LocalDate fin) {
        return count("""
            SELECT COUNT(a) FROM AlquilerVehiculo a
            WHERE a.vehiculo.id = ?1
            AND a.estado IN ('reservado', 'activo')
            AND a.fechaInicio <= ?3
            AND a.fechaFinPrevista >= ?2
            """, vehiculoId, inicio, fin) == 0;
    }
}
```

### 6.3 Servicios

```java
@ApplicationScoped
@Transactional
public class VehiculoService {

    @Inject VehiculoRepository vehiculoRepository;
    @Inject CategoriaVehiculoRepository categoriaRepository;
    @Inject EventProducer eventProducer;

    public VehiculoResponse crear(VehiculoRequest request) {
        CategoriaVehiculo categoria = categoriaRepository
            .findByIdOptional(request.getCategoriaId())
            .orElseThrow(() -> new BusinessException("Categoría no encontrada", 404));

        Vehiculo vehiculo = VehiculoMapper.toEntity(request, categoria);
        vehiculoRepository.persist(vehiculo);

        eventProducer.publicar("vehiculo.creado", VehiculoEvent.from(vehiculo));
        return VehiculoMapper.toResponse(vehiculo);
    }

    public Page<VehiculoResponse> listar(int page, int size, EstadoVehiculo estado) {
        PanacheQuery<Vehiculo> query = (estado != null)
            ? vehiculoRepository.find("estado = ?1 AND activo = true", estado)
            : vehiculoRepository.find("activo = true");

        return query.page(page, size).list()
            .stream()
            .map(VehiculoMapper::toResponse)
            .collect(Collectors.toList());
    }
}
```

### 6.4 Resources (endpoints REST)

```java
@Path("/api/v1/vehiculos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated                          // requiere JWT válido de Keycloak
@Tag(name = "Vehículos")
public class VehiculoResource {

    @Inject VehiculoService vehiculoService;
    @Inject JsonWebToken jwt;           // token inyectado por Quarkus OIDC

    @GET
    @RolesAllowed({"admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Listar vehículos")
    public Response listar(
        @QueryParam("page")   @DefaultValue("0")  int page,
        @QueryParam("size")   @DefaultValue("20") int size,
        @QueryParam("estado") EstadoVehiculo estado
    ) {
        return Response.ok(vehiculoService.listar(page, size, estado)).build();
    }

    @POST
    @RolesAllowed({"admin", "agente_vehiculos"})
    @Operation(summary = "Registrar vehículo")
    public Response crear(@Valid VehiculoRequest request) {
        return Response.status(201)
            .entity(vehiculoService.crear(request))
            .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"admin", "agente_vehiculos"})
    public Response actualizar(@PathParam("id") UUID id, @Valid VehiculoRequest request) {
        return Response.ok(vehiculoService.actualizar(id, request)).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"admin"})
    public Response darBaja(@PathParam("id") UUID id) {
        vehiculoService.darBaja(id);
        return Response.noContent().build();
    }
}
```

### 6.5 DTOs

```java
// Request con validaciones
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiculoRequest {

    @NotNull(message = "La categoría es requerida")
    private UUID categoriaId;

    @NotBlank(message = "La marca es requerida")
    @Size(max = 60)
    private String marca;

    @NotBlank(message = "El modelo es requerido")
    @Size(max = 60)
    private String modelo;

    @NotNull
    @Min(1990) @Max(2030)
    private Integer anio;

    @NotBlank
    @Pattern(regexp = "^[A-Z0-9\\-]{4,10}$", message = "Placa inválida")
    private String placa;

    private String color;
    private String nroChasis;
    private String nroMotor;
    private String tipoCombustible;
    private BigDecimal capacidadTanque;
}

// Response (nunca exponer entidad directamente)
@Data
@Builder
public class VehiculoResponse {
    private UUID id;
    private UUID categoriaId;
    private String categoriaNombre;
    private String marca;
    private String modelo;
    private Integer anio;
    private String placa;
    private String color;
    private Integer kilometrajeActual;
    private EstadoVehiculo estado;
    private String imagenPrincipalUrl;
    private OffsetDateTime createdAt;
}
```

### 6.6 Manejo de errores

```java
// Excepción de negocio
@Getter
public class BusinessException extends RuntimeException {
    private final int statusCode;

    public BusinessException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
}

// Mapper global de excepciones
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<BusinessException> {

    @Override
    public Response toResponse(BusinessException ex) {
        return Response.status(ex.getStatusCode())
            .entity(Map.of(
                "error",     ex.getMessage(),
                "status",    ex.getStatusCode(),
                "timestamp", OffsetDateTime.now()
            ))
            .build();
    }
}
```

### 6.7 Eventos RabbitMQ

```java
// Productor
@ApplicationScoped
public class EventProducer {

    @Inject
    @Channel("eventos-out")
    Emitter<String> emitter;

    @Inject ObjectMapper objectMapper;

    public void publicar(String tipo, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(
                Map.of("tipo", tipo, "payload", payload, "timestamp", Instant.now())
            );
            emitter.send(json);
        } catch (JsonProcessingException e) {
            Log.error("Error al publicar evento: " + tipo, e);
        }
    }
}

// Consumidor (en ms-notificaciones, ms-auditoria)
@ApplicationScoped
public class AlquilerEventConsumer {

    @Incoming("alquiler-events-in")
    public void consumir(String mensaje) {
        // procesar evento
        Log.infof("Evento recibido: %s", mensaje);
    }
}
```

---

## 7. Seguridad con Keycloak

### 7.1 Realm `alquileres` — configuración mínima

```
Realm:   alquileres
Clients: ms-auth, ms-clientes, ms-vehiculos, ms-alquileres-v,
         ms-inmuebles, ms-arrendamientos, ms-pagos, rental-web
Roles de realm:
  - super_admin
  - admin
  - agente_vehiculos
  - agente_inmuebles
  - agente_cobranzas
  - supervisor
```

### 7.2 Flujo de autenticación

```
1.  Angular inicia → KeycloakService.init() verifica sesión activa
2.  Si no hay sesión → redirige a Keycloak login page
3.  Usuario ingresa credenciales en Keycloak
4.  Keycloak emite access_token (JWT) + refresh_token
5.  Angular almacena tokens en memoria (NO en localStorage)
6.  AuthInterceptor adjunta en cada request:
      Authorization: Bearer <access_token>
7.  Traefik valida la firma del JWT contra JWKS del realm
8.  El microservicio recibe el request con el JWT ya validado
9.  Quarkus OIDC inyecta JsonWebToken con los claims
10. El backend extrae jwt.getClaim("sub") y busca en tabla usuarios:
      SELECT * FROM usuarios WHERE keycloak_sub = $sub AND activo = true
11. Con el usuario resuelto, @RolesAllowed verifica el rol del realm
12. Si el endpoint lo requiere, se consultan permisos granulares de la BD
```

### 7.3 Claims esperados en el JWT

```json
{
  "sub":                "uuid-del-usuario-en-keycloak",
  "email":              "agente@empresa.com",
  "given_name":         "Juan",
  "family_name":        "Pérez",
  "realm_access": {
    "roles": ["agente_vehiculos"]
  },
  "exp": 1234567890
}
```

---

## 8. Docker Compose completo

```yaml
# docker-compose.yml
version: "3.9"

services:

  # ── Base de datos ────────────────────────────────────────────
  postgres:
    image: postgres:15-alpine
    container_name: rental-postgres
    ports:
      - "5433:5432"
    environment:
      POSTGRES_USER:     postgres
      POSTGRES_PASSWORD: postgres
    volumes:
      - pg_data:/var/lib/postgresql/data
      - ./infrastructure/postgres/init-databases.sql:/docker-entrypoint-initdb.d/init.sql
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5

  pgadmin:
    image: dpage/pgadmin4
    container_name: rental-pgadmin
    ports:
      - "5050:80"
    environment:
      PGADMIN_DEFAULT_EMAIL:    admin@rental.com
      PGADMIN_DEFAULT_PASSWORD: admin
    depends_on:
      - postgres

  # ── Keycloak ─────────────────────────────────────────────────
  keycloak:
    image: quay.io/keycloak/keycloak:24.0
    container_name: rental-keycloak
    command: start-dev --import-realm
    ports:
      - "8080:8080"
    environment:
      KEYCLOAK_ADMIN:          admin
      KEYCLOAK_ADMIN_PASSWORD: admin
      KC_DB:                   postgres
      KC_DB_URL:               jdbc:postgresql://postgres:5432/db_keycloak
      KC_DB_USERNAME:          postgres
      KC_DB_PASSWORD:          postgres
    volumes:
      - ./infrastructure/keycloak/realm-export.json:/opt/keycloak/data/import/realm.json
    depends_on:
      postgres:
        condition: service_healthy

  # ── RabbitMQ ─────────────────────────────────────────────────
  rabbitmq:
    image: rabbitmq:3.13-management-alpine
    container_name: rental-rabbitmq
    ports:
      - "5672:5672"    # AMQP
      - "15672:15672"  # Management UI
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
    volumes:
      - rmq_data:/var/lib/rabbitmq

  # ── MinIO (almacenamiento de archivos / PDFs / imágenes) ─────
  minio:
    image: minio/minio
    container_name: rental-minio
    command: server /data --console-address ":9001"
    ports:
      - "9000:9000"   # S3 API
      - "9001:9001"   # Console
    environment:
      MINIO_ROOT_USER:     minioadmin
      MINIO_ROOT_PASSWORD: minioadmin
    volumes:
      - minio_data:/data

  # ── API Gateway (Traefik) ─────────────────────────────────────
  traefik:
    image: traefik:3.0
    container_name: rental-traefik
    ports:
      - "80:80"
      - "8888:8080"   # Traefik dashboard
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock:ro
      - ./infrastructure/traefik/traefik.yml:/etc/traefik/traefik.yml

  # ── Microservicios ───────────────────────────────────────────
  ms-auth:
    build: ./backend/ms-auth
    container_name: rental-ms-auth
    ports:
      - "8081:8081"
    environment:
      DB_HOST:                postgres
      DB_NAME:                db_auth
      DB_USER:                postgres
      DB_PASSWORD:            postgres
      KEYCLOAK_URL:           http://keycloak:8080
      KEYCLOAK_REALM:         alquileres
      KEYCLOAK_CLIENT_ID:     ms-auth
      KEYCLOAK_CLIENT_SECRET: secret
      RABBITMQ_HOST:          rabbitmq
    depends_on:
      postgres:
        condition: service_healthy
      keycloak:
        condition: service_started

  ms-clientes:
    build: ./backend/ms-clientes
    container_name: rental-ms-clientes
    ports:
      - "8082:8082"
    environment:
      DB_HOST:     postgres
      DB_NAME:     db_clientes
      DB_USER:     postgres
      DB_PASSWORD: postgres
      KEYCLOAK_URL:   http://keycloak:8080
      KEYCLOAK_REALM: alquileres
      RABBITMQ_HOST:  rabbitmq
    depends_on:
      postgres:
        condition: service_healthy

  ms-vehiculos:
    build: ./backend/ms-vehiculos
    container_name: rental-ms-vehiculos
    ports:
      - "8083:8083"
    environment:
      DB_HOST:     postgres
      DB_NAME:     db_vehiculos
      DB_USER:     postgres
      DB_PASSWORD: postgres
      KEYCLOAK_URL:   http://keycloak:8080
      KEYCLOAK_REALM: alquileres
      RABBITMQ_HOST:  rabbitmq
      MINIO_URL:      http://minio:9000
    depends_on:
      postgres:
        condition: service_healthy

  ms-alquileres-v:
    build: ./backend/ms-alquileres-v
    container_name: rental-ms-alquileres-v
    ports:
      - "8084:8084"
    environment:
      DB_HOST:              postgres
      DB_NAME:              db_alquileres_v
      DB_USER:              postgres
      DB_PASSWORD:          postgres
      KEYCLOAK_URL:         http://keycloak:8080
      KEYCLOAK_REALM:       alquileres
      RABBITMQ_HOST:        rabbitmq
      MS_VEHICULOS_URL:     http://ms-vehiculos:8083
      MS_CLIENTES_URL:      http://ms-clientes:8082
    depends_on:
      postgres:
        condition: service_healthy

  ms-inmuebles:
    build: ./backend/ms-inmuebles
    container_name: rental-ms-inmuebles
    ports:
      - "8085:8085"
    environment:
      DB_HOST:     postgres
      DB_NAME:     db_inmuebles
      DB_USER:     postgres
      DB_PASSWORD: postgres
      KEYCLOAK_URL:   http://keycloak:8080
      KEYCLOAK_REALM: alquileres
      RABBITMQ_HOST:  rabbitmq
      MINIO_URL:      http://minio:9000
    depends_on:
      postgres:
        condition: service_healthy

  ms-arrendamientos:
    build: ./backend/ms-arrendamientos
    container_name: rental-ms-arrendamientos
    ports:
      - "8086:8086"
    environment:
      DB_HOST:              postgres
      DB_NAME:              db_arrendamientos
      DB_USER:              postgres
      DB_PASSWORD:          postgres
      KEYCLOAK_URL:         http://keycloak:8080
      KEYCLOAK_REALM:       alquileres
      RABBITMQ_HOST:        rabbitmq
      MS_INMUEBLES_URL:     http://ms-inmuebles:8085
      MS_CLIENTES_URL:      http://ms-clientes:8082
    depends_on:
      postgres:
        condition: service_healthy

  ms-pagos:
    build: ./backend/ms-pagos
    container_name: rental-ms-pagos
    ports:
      - "8087:8087"
    environment:
      DB_HOST:     postgres
      DB_NAME:     db_pagos
      DB_USER:     postgres
      DB_PASSWORD: postgres
      KEYCLOAK_URL:   http://keycloak:8080
      KEYCLOAK_REALM: alquileres
      RABBITMQ_HOST:  rabbitmq
      MINIO_URL:      http://minio:9000
    depends_on:
      postgres:
        condition: service_healthy

  ms-notificaciones:
    build: ./backend/ms-notificaciones
    container_name: rental-ms-notificaciones
    ports:
      - "8088:8088"
    environment:
      DB_HOST:        postgres
      DB_NAME:        db_notif
      DB_USER:        postgres
      DB_PASSWORD:    postgres
      RABBITMQ_HOST:  rabbitmq
    depends_on:
      - rabbitmq
      - postgres

  ms-auditoria:
    build: ./backend/ms-auditoria
    container_name: rental-ms-auditoria
    ports:
      - "8089:8089"
    environment:
      DB_HOST:       postgres
      DB_NAME:       db_audit
      DB_USER:       postgres
      DB_PASSWORD:   postgres
      RABBITMQ_HOST: rabbitmq
    depends_on:
      - rabbitmq
      - postgres

  ms-config:
    build: ./backend/ms-config
    container_name: rental-ms-config
    ports:
      - "8090:8090"
    environment:
      DB_HOST:     postgres
      DB_NAME:     db_config
      DB_USER:     postgres
      DB_PASSWORD: postgres
      KEYCLOAK_URL:   http://keycloak:8080
      KEYCLOAK_REALM: alquileres
    depends_on:
      postgres:
        condition: service_healthy

  # ── Frontend ─────────────────────────────────────────────────
  frontend:
    build: ./frontend/rental-web
    container_name: rental-frontend
    ports:
      - "4200:80"
    depends_on:
      - traefik

volumes:
  pg_data:
  rmq_data:
  minio_data:
```

---

## 9. Script de inicialización de bases de datos

```sql
-- infrastructure/postgres/init-databases.sql
-- Se ejecuta automáticamente al levantar el contenedor de PostgreSQL

CREATE DATABASE db_keycloak;
CREATE DATABASE db_auth;
CREATE DATABASE db_clientes;
CREATE DATABASE db_vehiculos;
CREATE DATABASE db_alquileres_v;
CREATE DATABASE db_inmuebles;
CREATE DATABASE db_arrendamientos;
CREATE DATABASE db_pagos;
CREATE DATABASE db_notif;
CREATE DATABASE db_audit;
CREATE DATABASE db_config;
```

---

## 10. Contrato de APIs REST

### Prefijos de rutas

```
/api/v1/auth/usuarios
/api/v1/clientes
/api/v1/clientes/{id}/documentos
/api/v1/vehiculos
/api/v1/vehiculos/categorias
/api/v1/vehiculos/{id}/imagenes
/api/v1/vehiculos/{id}/mantenimientos
/api/v1/alquileres-vehiculo
/api/v1/alquileres-vehiculo/{id}/cargos
/api/v1/inmuebles
/api/v1/inmuebles/tipos
/api/v1/inmuebles/{id}/imagenes
/api/v1/inmuebles/{id}/mantenimientos
/api/v1/arrendamientos
/api/v1/arrendamientos/{id}/cuotas
/api/v1/arrendamientos/{id}/inspecciones
/api/v1/arrendamientos/{id}/cargos
/api/v1/pagos
/api/v1/pagos/{id}/recibo
/api/v1/config
```

### Paginación estándar

Todos los endpoints de listado reciben `?page=0&size=20` y devuelven:

```json
{
  "content":        [],
  "page":           0,
  "size":           20,
  "totalElements":  100,
  "totalPages":     5,
  "first":          true,
  "last":           false
}
```

### Respuesta de error estándar

```json
{
  "status":    404,
  "error":     "Vehículo no encontrado",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

---

## 11. Comunicación entre microservicios

### Síncrona (REST Client Reactive)

Se usa cuando la respuesta es necesaria en el mismo request, por ejemplo al crear un alquiler
el `ms-alquileres-v` necesita verificar que el vehículo existe y está disponible.

```java
@RegisterRestClient(configKey = "ms-vehiculos")
@Path("/api/v1/vehiculos")
public interface VehiculoClient {

    @GET
    @Path("/{id}")
    VehiculoResponse buscarPorId(@PathParam("id") UUID id);

    @GET
    @Path("/{id}/disponibilidad")
    DisponibilidadResponse verificarDisponibilidad(
        @PathParam("id") UUID id,
        @QueryParam("inicio") LocalDate inicio,
        @QueryParam("fin")    LocalDate fin
    );
}

# application.properties
quarkus.rest-client.ms-vehiculos.url=${MS_VEHICULOS_URL:http://localhost:8083}
```

### Asíncrona (RabbitMQ)

Se usa para notificar a otros servicios sin bloquear. Los exchanges y queues siguen la convención:

```
Exchange: rental.events   (tipo: topic)

Routing keys:
  vehiculo.creado
  vehiculo.estado.cambiado
  alquiler_vehiculo.creado
  alquiler_vehiculo.completado
  alquiler_vehiculo.en_mora
  inmueble.creado
  arrendamiento.creado
  arrendamiento.en_mora
  cuota.vencida
  pago.registrado
  cliente.lista_negra
```

```properties
# Productor (ms-alquileres-v)
mp.messaging.outgoing.eventos-out.connector=smallrye-rabbitmq
mp.messaging.outgoing.eventos-out.exchange.name=rental.events
mp.messaging.outgoing.eventos-out.routing-key=alquiler_vehiculo.creado

# Consumidor (ms-notificaciones)
mp.messaging.incoming.alquiler-events-in.connector=smallrye-rabbitmq
mp.messaging.incoming.alquiler-events-in.exchange.name=rental.events
mp.messaging.incoming.alquiler-events-in.queue.name=notif.alquileres
mp.messaging.incoming.alquiler-events-in.binding-keys=alquiler_vehiculo.*,arrendamiento.*,cuota.*,pago.*
```

---

## 12. División de trabajo — 4 desarrolladores

| Dev | Microservicios | Frontend modules |
|---|---|---|
| Dev 1 | `ms-auth` + `ms-clientes` + `ms-config` | `core/auth` · `features/clientes` · `features/configuracion` |
| Dev 2 | `ms-vehiculos` + `ms-alquileres-v` | `features/vehiculos` · `features/alquileres` |
| Dev 3 | `ms-inmuebles` + `ms-arrendamientos` | `features/inmuebles` · `features/arrendamientos` |
| Dev 4 | `ms-pagos` + `ms-notificaciones` + `ms-auditoria` | `features/pagos` · `features/dashboard` |

> Dev 4 también es responsable del `docker-compose.yml`, Traefik, MinIO y el realm de Keycloak.

---

## 13. Puertos y URLs locales de referencia

| Servicio | URL local |
|---|---|
| Frontend Angular | http://localhost:4200 |
| Traefik Dashboard | http://localhost:8888 |
| Keycloak Admin | http://localhost:8080/admin (admin / admin) |
| RabbitMQ Management | http://localhost:15672 (guest / guest) |
| MinIO Console | http://localhost:9001 (minioadmin / minioadmin) |
| pgAdmin | http://localhost:5050 (admin@rental.com / admin) |
| PostgreSQL | localhost:5433 (postgres / postgres) |
| ms-auth Swagger | http://localhost:8081/swagger-ui |
| ms-clientes Swagger | http://localhost:8082/swagger-ui |
| ms-vehiculos Swagger | http://localhost:8083/swagger-ui |
| ms-alquileres-v Swagger | http://localhost:8084/swagger-ui |
| ms-inmuebles Swagger | http://localhost:8085/swagger-ui |
| ms-arrendamientos Swagger | http://localhost:8086/swagger-ui |
| ms-pagos Swagger | http://localhost:8087/swagger-ui |
| ms-notificaciones Swagger | http://localhost:8088/swagger-ui |
| ms-auditoria Swagger | http://localhost:8089/swagger-ui |
| ms-config Swagger | http://localhost:8090/swagger-ui |

---

## 14. Reglas de negocio críticas

### Vehículos

- Un vehículo solo puede tener un alquiler activo o reservado a la vez. Verificar antes de crear.
- Al completar un alquiler, actualizar `vehiculos.kilometraje_actual = km_retorno`.
- Si `km_retorno > km_salida + (km_libre_dia * dias)`, crear automáticamente un cargo adicional.
- Si `combustible_retorno < combustible_salida`, crear cargo adicional por diferencia.
- Al entrar a mantenimiento, cambiar `estado = 'en_mantenimiento'` y bloquear nuevas reservas.

### Inmuebles

- Un inmueble solo puede tener un arrendamiento activo a la vez.
- Al crear arrendamiento, generar automáticamente todas las `cuotas_arrendamiento` del periodo.
- Aplicar mora diaria pasados `dias_gracia_mora` días del vencimiento. Consultar `configuracion`.
- Al finalizar arrendamiento, crear inspección de salida obligatoria antes de cerrar.
- La devolución del depósito se gestiona como un pago de tipo `devolucion`.

### Pagos

- `pagos.referencia_id` apunta a `alquileres_vehiculo.id` o `arrendamientos.id` según `tipo_origen`.
- Todo pago procesado genera automáticamente un recibo con número secuencial prefijado.
- Un pago en estado `fallido` puede reintentarse creando un nuevo registro; no se modifica el original.

### Clientes

- Un cliente en `lista_negra = true` no puede crear nuevos alquileres ni arrendamientos.
- El campo `creado_por` en `clientes` referencia al `usuarios.id` del agente que lo registró.
