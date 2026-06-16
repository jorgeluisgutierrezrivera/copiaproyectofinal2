# Módulo 01 — Config

> Spec de desarrollo. Se aprueba en **GATE 1** antes de codear.
> Estado actual: 🟠 SPEC EN REVISIÓN · Backend: `ms-config` (puerto 8090, BD `db_config`) ·
> Frontend: `features/configuracion`
>
> Primer microservicio Quarkus del proyecto. Establece el **patrón base** (estructura de paquetes,
> Flyway + `validate`, OIDC/Keycloak, paginación, manejo de errores, Dockerfile, router Traefik,
> `@QuarkusTest`) que reutilizarán los módulos siguientes.

---

## 1. Objetivo y alcance

**Qué resuelve:** parámetros de negocio del sistema (moneda, tasa de mora, días de gracia, prefijos
de contrato/recibo, datos de la empresa) como tabla **clave-valor**, consultables por los demás
módulos y editables por administradores desde la UI — sin tocar código.

**Entra (in scope):**
- `ms-config` con la entidad `Configuracion`, su repositorio, servicio, DTOs, resource REST y Flyway.
- API `/api/v1/config`: listar (paginado), obtener por clave, crear y actualizar parámetros.
- Seguridad: lectura para cualquier token válido; escritura solo `admin`/`super_admin`.
- `application.properties`, `Dockerfile`, servicio en `docker-compose.yml` y router en Traefik.
- Feature Angular `features/configuracion`: tabla de parámetros + edición (form reactivo) para admin.
- Tests backend (`@QuarkusTest` con Dev Services) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- Resolución de `updated_by` contra `usuarios` (ms-auth aún no existe → se guarda el `sub` del JWT
  como referencia; se enlazará a `usuarios.id` cuando exista ms-auth — ver §10).
- Caché de parámetros (posible mejora post-MVP).
- Eventos RabbitMQ (config no emite/consume eventos).
- Borrado de parámetros (las claves del sistema no se eliminan; solo se crean/editan).

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_config`, Keycloak (realm/clients), Traefik, shell Angular + `core/auth` |

- **REST Clients que define:** ninguno (ms-config no llama a otros servicios).
- **Es consumido por (futuro):** ms-arrendamientos (mora), ms-pagos (prefijo recibo), etc. — cada
  uno definirá su REST Client hacia `/api/v1/config/{clave}` en su propio módulo.
- **Eventos:** ninguno.

## 3. Modelo de datos del módulo

**Tabla propia:** `configuracion` (BD `db_config`). DDL gestionado por **Flyway**
(`src/main/resources/db/migration/V1__init_config.sql`), derivado de `docs/schema_full.sql`.

```sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE configuracion (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    clave       VARCHAR(80) NOT NULL UNIQUE,
    valor       TEXT        NOT NULL,
    descripcion TEXT,
    updated_by  UUID,                         -- ref. lógica a usuarios.id (sin FK física; ms-auth futuro)
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
-- + seeds (los 9 parámetros de schema_full.sql): moneda, tasa_mora_diaria, dias_gracia_mora,
--   prefijo_contrato_v, prefijo_contrato_i, prefijo_recibo, email_remitente, nombre_empresa, keycloak_realm
```

**Entidad JPA:** `Configuracion extends PanacheEntityBase`, PK `UUID` (`@GeneratedValue`),
`@PreUpdate` para `updatedAt`. Sin enums. Sin relaciones físicas.

> Decisión: `updated_by` queda **nullable** y sin FK (la tabla `usuarios` vive en otra BD/servicio).
> Se rellena con el `sub` del JWT del editor; se reconciliará con `usuarios.id` al existir ms-auth.

## 4. Contrato de API

> Prefijo: `/api/v1/config`. Paginación estándar `?page=0&size=20`. JWT requerido (`@Authenticated`).

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/config` | autenticado | — | `Page<ConfiguracionResponse>` | 200 |
| GET | `/api/v1/config/{clave}` | autenticado | — | `ConfiguracionResponse` | 200 / 404 |
| POST | `/api/v1/config` | admin, super_admin | `ConfiguracionRequest` | `ConfiguracionResponse` | 201 / 400 / 403 / 409 |
| PUT | `/api/v1/config/{clave}` | admin, super_admin | `ConfiguracionUpdateRequest` | `ConfiguracionResponse` | 200 / 400 / 403 / 404 |

**DTOs:**
- `ConfiguracionRequest`: `clave` (`@NotBlank`, `@Size(max=80)`, `@Pattern("^[a-z0-9_]+$")`),
  `valor` (`@NotBlank`), `descripcion` (`@Size(max=255)`, opcional).
- `ConfiguracionUpdateRequest`: `valor` (`@NotBlank`), `descripcion` (opcional). La clave no se cambia.
- `ConfiguracionResponse`: `id`, `clave`, `valor`, `descripcion`, `updatedAt`.

**Errores** (formato `{ status, error, timestamp }` vía `GlobalExceptionMapper` + `BusinessException`):
- 404 `Parámetro no encontrado: <clave>` · 409 `La clave ya existe: <clave>` · 400 validación de Bean.

**Paginación** (envelope estándar reusable `PageResponse<T>`):
`{ content, page, size, totalElements, totalPages, first, last }`.

## 5. Reglas de negocio

1. **`clave` única** e inmutable: el POST rechaza claves duplicadas (409); el PUT no permite
   cambiar la clave (solo `valor`/`descripcion`).
2. **Formato de clave:** minúsculas, dígitos y guion bajo (`^[a-z0-9_]+$`).
3. **Escritura restringida:** crear/editar solo `admin` o `super_admin`; el resto recibe 403.
4. **Lectura abierta a tokens válidos:** cualquier identidad autenticada (usuarios y *service
   accounts* de otros microservicios) puede leer, para resolver parámetros vía REST.
5. **Auditoría mínima:** cada escritura actualiza `updated_at` (=`now()`) y `updated_by` (=`sub` del JWT).
6. **Getters tipados internos** (helper en el servicio): `getString/getInt/getDecimal/getBoolean(clave)`
   para uso interno y futura exposición a otros servicios; la API expone `valor` como texto.

## 6. Mensajería (RabbitMQ)

No aplica. `ms-config` no emite ni consume eventos.

## 7. Frontend (feature Angular `features/configuracion`)

- **Ruta (lazy):** `/configuracion` → `features/configuracion`, protegida por `authGuard`.
  Enlace en la toolbar del shell (visible para todos; la edición se gatea por rol).
- **Componentes (standalone):**
  - `ConfiguracionList` — tabla Material (`mat-table`) con `clave`, `valor`, `descripcion` y acción
    *Editar* (botón visible solo si el usuario tiene rol `admin`/`super_admin`, vía `KeycloakService.hasRole`).
  - `ConfiguracionForm` (diálogo Material) — form reactivo para editar `valor` y `descripcion`
    (validación equivalente al backend); y para crear (clave + valor + descripcion).
- **Servicio HTTP `ConfigService`:** `listar(page,size)`, `obtener(clave)`, `crear(req)`, `actualizar(clave,req)`.
- **Estado NgRx (slice `configuracion`):** actions (`load/loadSuccess/loadFailure`, `update/updateSuccess`),
  reducer, effects (llaman a `ConfigService`), selectors (`selectAllConfig`, `selectLoading`).
- **Errores:** `api-error.interceptor` ya central; el componente muestra mensaje (snackbar) en 4xx.

| Endpoint backend | Uso en UI |
|---|---|
| `GET /api/v1/config` | tabla de parámetros |
| `PUT /api/v1/config/{clave}` | guardar edición (solo admin) |
| `POST /api/v1/config` | crear parámetro (solo admin) |

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + Dev Services Postgres + `@TestSecurity` para roles):**
1. `GET /api/v1/config` → 200 y contiene los 9 seeds.
2. `GET /api/v1/config/moneda` → 200, `valor=BOB`.
3. `GET /api/v1/config/no_existe` → 404.
4. `POST` como `admin` válido → 201 y persiste.
5. `POST` inválido (clave en blanco / patrón inválido) → 400.
6. `POST` clave duplicada → 409.
7. `PUT /api/v1/config/dias_gracia_mora` como `admin` → 200, valor actualizado.
8. `POST`/`PUT` como `agente_cobranzas` (sin permiso) → 403.
- **Unitarios de servicio:** `obtener` lanza `BusinessException(404)`; `crear` rechaza duplicado (409);
  getter tipado parsea (`getInt("dias_gracia_mora")==3`).

**Frontend (vitest):**
- `ConfigService` con `HttpTestingController`: `listar` y `actualizar` arman bien la request.
- `ConfiguracionList`: renderiza filas; oculta *Editar* si el usuario no es admin (KeycloakService mockeado).

**Smoke E2E del módulo (UI → API → DB con JWT real):**
- Login `admin.demo` → `/configuracion` → editar `dias_gracia_mora` de `3` a `5` → guardar →
  recargar muestra `5` → verificar en `db_config` que el valor persiste.
- Permisos: el caso 403 queda cubierto a nivel API por `@TestSecurity`; en UI, el botón *Editar* se
  oculta para roles no-admin (se añade usuario demo `agente.demo` al realm para verificarlo — ver §10).

**Conteo acumulado esperado:** M00 dejó 5 (plataforma) + 5 (front). Este módulo añade ~8 backend +
~5 front → **suite ≈ 13** (8 backend + 5 front del módulo), más los 5 smoke checks de plataforma.

## 9. Definition of Done del módulo

### Backend
- [x] Estructura `com.rental.config` (config/domain/repository/service/resource/dto/mapper/exception).
- [x] Entidad `Configuracion` (PanacheEntityBase, UUID, `@PreUpdate`) + Flyway `V1__init_config.sql` con seeds.
- [x] `ConfiguracionRepository` (`PanacheRepositoryBase<Configuracion, UUID>`, `findByClave`).
- [x] `ConfigService` (`@ApplicationScoped`, `@Transactional` en escrituras) con reglas §5 + getters tipados.
- [x] `ConfigResource` (`@Authenticated`, `@RolesAllowed`, OpenAPI, paginación estándar).
- [x] DTOs request (Bean Validation) + response; `ConfigMapper`; `GlobalExceptionMapper` + `BusinessException` + `PageResponse` + `ValidationExceptionMapper`.
- [x] `application.properties` (puerto 8090, datasource `db_config`, OIDC client `ms-config`, Flyway, CORS, OpenAPI, health).
- [x] `Dockerfile` + servicio `ms-config` en `docker-compose.yml` + router Traefik `/api/v1/config` (file provider).
- [x] `mvn test` verde (12/12); levanta en Docker; perfil prod; `/health` y Swagger UI disponibles.

### Frontend
- [x] `features/configuracion` (componentes standalone, ruta lazy + authGuard, enlace en shell).
- [x] `ConfigService` HTTP; slice NgRx (actions/`createFeature`/effects/selectors).
- [x] Form reactivo validado; edición gateada por rol; manejo de error (snackbar).
- [x] `ng build` (dev+prod) + `ng lint` limpios; tests vitest del módulo en verde (9/9).

### Integración
- [x] Smoke E2E ejecutado: token real → `GET/PUT /api/v1/config` vía Traefik; `dias_gracia_mora` 3→5
      persiste en `db_config`; 401 sin token. 403 de no-admin cubierto por `@TestSecurity` backend.
- [x] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #2 y `lessons.md` actualizados.

### Verificación realizada (2026-06-16)
- **Backend 12/12** (`mvn test`): `ConfigResourceTest` (9: listar, obtener, 404, 401, crear 201/400/409,
  actualizar 200, 403) + `ConfigServiceTest` (3: getInt, 404, 409).
- **Frontend 9/9** (vitest): `ConfigService` (2) + `Configuracion` componente (2) + base (App 2, Keycloak 3).
- **Suite acumulada ≈ 21** (12 backend + 9 front) + 5 smoke checks de plataforma (M00).
- **E2E** vía Traefik con JWT de `admin.demo`: listado (9), edición 3→5 persistida en DB, 401 sin token.
- **Divergencias técnicas:** tests backend contra el Postgres de infra (BD `db_config_test`,
  `flyway.clean-at-start`) en vez de Dev Services (Testcontainers no conecta con el named pipe de
  Docker Desktop); enrutamiento Traefik por **file provider** (no labels Docker); artefacto REST
  `quarkus-resteasy-reactive-jackson` (Quarkus 3.8.5); issuer Keycloak fijado a `localhost:8080`.

## 10. Decisiones y preguntas abiertas

**Decisiones tomadas:**
- **`updated_by` sin FK física** (nullable, guarda el `sub` del JWT). Se reconciliará con `usuarios.id`
  cuando exista ms-auth (Módulo 02). No bloquea este módulo.
- **Sin DELETE**: el dominio solo crea/edita parámetros (coherente con el permiso `configuracion:editar`).
- **Tests con Quarkus Dev Services** (Testcontainers Postgres automático) + `@TestSecurity` para roles,
  sin depender de un Keycloak real en la suite. Flyway corre las migraciones en el contenedor de test.
- **Despliegue para el smoke E2E:** `ms-config` se construye como imagen y corre en Docker detrás de
  Traefik (`/api/v1/config`). Para el inner-loop de desarrollo se podrá usar `mvn quarkus:dev` en 8090.
- **Usuario demo no-admin:** se añade `agente.demo` (rol `agente_cobranzas`, password demo) al
  `realm-export.json` para probar el 403 en UI. Aplicarlo requiere recrear Keycloak en dev
  (`docker compose down -v && docker compose up -d`, que reimporta el realm). Marcado como dato `[DEMO]`.

**Decisiones resueltas en GATE 1 (2026-06-16):**
1. **Estado del front:** ✅ **NgRx** (slice `configuracion`), por consistencia con el stack y como base
   para los módulos grandes.
2. **UI:** ✅ **solo editar** las claves existentes (valor/descripcion). El endpoint `POST` existe y se
   prueba, pero la creación de claves nuevas no se expone en la UI (son del sistema).
3. **Prueba 403:** ✅ a nivel **backend con `@TestSecurity`** (rol no-admin → 403); en la UI el botón
   *Editar* se oculta por rol. **No** se añade `agente.demo` al realm (sin `down -v`).

**Preguntas abiertas pendientes:** ninguna.
