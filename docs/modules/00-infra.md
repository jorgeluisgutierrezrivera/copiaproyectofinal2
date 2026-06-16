# Módulo 00 — Infraestructura

> Spec de desarrollo. **Aprobada en GATE 1 el 2026-06-16** (con correcciones).
> Estado actual: 🟡 INICIADO · Backend: plataforma (sin microservicio de negocio) ·
> Frontend: scaffold `rental-web` + `core/auth`
>
> **Correcciones aprobadas en GATE 1 (anulan a los specs globales donde difieran):**
> - Contraseña de `postgres` = **`1234`** (no `postgres`). Aplica en cascada a todos los módulos.
> - PostgreSQL del contenedor se publica en el puerto host **5433** (el `5432` del host lo ocupa un
>   **PostgreSQL local 18.4** preexistente). Interno sigue 5432. _Nota: en GATE 1 se pidió 5432, pero
>   al chocar con el PG local se corrigió a **5433** (= valor original del spec) — ver `lessons.md`
>   y el `fix(modulo-00-infra)` del Módulo 01._ Dev/test desde el host usan `localhost:5433`;
>   los contenedores usan `postgres:5432` por la red interna.
> - DDL por servicio con **Flyway** + `hibernate-orm.database.generation=validate`.
> - Enrutamiento del frontend a las APIs **vía Traefik** (`/api/v1/*`).
> - **Buckets MinIO** creados en infra: `contratos`, `recibos`, `imagenes`, `documentos`.
>
> Este módulo es **transversal**: no entrega un microservicio de dominio, sino la **plataforma
> base** sobre la que se montarán los 10 microservicios y el frontend. No crea tablas de negocio
> (cada módulo crea las suyas); solo deja las **bases de datos vacías** y los servicios de
> infraestructura corriendo y verificables.

---

## 1. Objetivo y alcance

**Qué resuelve:** levantar, con un solo `docker compose up`, toda la infraestructura compartida
(PostgreSQL, Keycloak, RabbitMQ, MinIO, Traefik, pgAdmin) y dejar el monorepo con su estructura de
carpetas, el scaffold del frontend Angular y el núcleo de autenticación (`core/auth`) listos para
que el Módulo 01 en adelante solo añada su microservicio + su feature.

**Entra (in scope):**
- Estructura de carpetas del monorepo (`backend/`, `frontend/`, `infrastructure/`, `docs/` ya existe).
- `docker-compose.yml` con los 6 servicios de infraestructura + volúmenes + healthchecks + red.
- `.env.example` con todas las variables de entorno usadas por la plataforma.
- `infrastructure/postgres/init-databases.sql` → crea las **11 bases de datos vacías**.
- `infrastructure/keycloak/realm-export.json` → realm `alquileres` con clients y roles preconfigurados.
- `infrastructure/traefik/traefik.yml` + `dynamic.yml` → gateway con dashboard y routing base
  (los routers `/api/v1/*` por microservicio se añaden a medida que cada módulo entra).
- `infrastructure/rabbitmq/rabbitmq.conf` → broker con plugin management.
- `infrastructure/minio/` (init) → crea los buckets base `contratos`, `recibos`, `imagenes`,
  `documentos` al arrancar (contenedor `mc` de un solo uso).
- Scaffold **Angular 21** en `frontend/rental-web` (standalone, NgRx, Angular Material) con:
  `core/auth` (keycloak.service, auth.guard, auth.interceptor), `app.config.ts`, `app.routes.ts`,
  `environments/`, layout shell mínimo (login/logout + ruta protegida de prueba).
- Verificación: todos los servicios `healthy`, realm importado, 11 DBs creadas, `ng build` OK y
  **login real contra Keycloak** desde el shell Angular.

**NO entra (out of scope):**
- Tablas de negocio / entidades JPA (las crea cada módulo).
- Microservicios Quarkus de dominio (empiezan en Módulo 01).
- Features de negocio del frontend (`features/*`) — solo el shell y `core/`.
- Reglas de negocio, mensajería de dominio, reportes.

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| — (es el primer módulo) | — |

- **Habilita a:** todos los módulos siguientes (DBs, Keycloak, RabbitMQ, MinIO, Traefik, shell Angular).
- **REST Clients:** ninguno.
- **Eventos:** ninguno (RabbitMQ queda disponible pero sin productores/consumidores aún).

## 3. Modelo de datos del módulo

> Infra **no** define entidades. Solo crea las bases de datos vacías. El DDL de tablas es
> responsabilidad de cada microservicio (vía Hibernate o Flyway en su propio módulo).

**`infrastructure/postgres/init-databases.sql`** (se ejecuta al primer arranque del contenedor):

```sql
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

- **Extensiones** (`uuid-ossp`, `pgcrypto`): se crearán **por base** cuando cada módulo las necesite
  (no en la base `postgres`). Se documenta aquí como decisión (ver §10).

## 4. "Contrato" de la plataforma (puertos, URLs y credenciales locales)

No hay API REST en este módulo. El contrato son los **endpoints de infraestructura** que los demás
módulos consumirán:

| Servicio | URL local | Credenciales | Healthcheck |
|---|---|---|---|
| PostgreSQL | `localhost:5433` | postgres / 1234 | `pg_isready -U postgres` (interno 5432) |
| pgAdmin | http://localhost:5050 | admin@rental.com / admin | HTTP 200 |
| Keycloak | http://localhost:8080 | admin / admin | realm `alquileres` accesible |
| RabbitMQ AMQP | `localhost:5672` | guest / guest | — |
| RabbitMQ UI | http://localhost:15672 | guest / guest | HTTP 200 |
| MinIO API | http://localhost:9000 | minioadmin / minioadmin | `/minio/health/ready` |
| MinIO Console | http://localhost:9001 | minioadmin / minioadmin | HTTP 200 |
| Traefik proxy | http://localhost:80 | — | dashboard arriba |
| Traefik dashboard | http://localhost:8888 | — | HTTP 200 |
| Frontend (dev) | http://localhost:4200 | login Keycloak | `ng serve` |

> Puertos del `project-spec.md` §13, **salvo PostgreSQL**: por corrección de GATE 1 se publica en
> **5432** (interno 5432) con contraseña **`1234`**. Los demás puertos se mantienen.

## 5. Reglas / invariantes de la plataforma

1. **Una sola red** Docker (`rental-net`) conecta todos los servicios; entre contenedores se usan
   nombres de servicio (`postgres`, `keycloak`, `rabbitmq`, `minio`) y puertos **internos**.
2. **Healthchecks reales**: `postgres` expone healthcheck con su puerto **interno** (5432); todo
   `depends_on` de base de datos usa `condition: service_healthy` (lección preventiva, ver §10).
3. **Realm idempotente**: Keycloak arranca con `start-dev --import-realm`; el realm `alquileres` se
   importa desde `realm-export.json`. Reimportar no debe romper el arranque.
4. **Persistencia**: volúmenes nombrados para Postgres (`pg_data`), RabbitMQ (`rmq_data`) y MinIO
   (`minio_data`). `docker compose down` conserva datos; `down -v` los borra (reset limpio).
5. **Secrets fuera de git**: credenciales y secrets de client van por variables de entorno;
   `.env` está en `.gitignore`, solo se versiona `.env.example`.
6. **El frontend no guarda tokens en localStorage**: los tokens viven en memoria (keycloak-js).

## 6. Keycloak — realm `alquileres`

- **Realm:** `alquileres`.
- **Roles de realm:** `super_admin`, `admin`, `agente_vehiculos`, `agente_inmuebles`,
  `agente_cobranzas`, `supervisor`.
- **Clients:**
  - `rental-web` → **público** (standard flow + PKCE), `redirectUris: http://localhost:4200/*`,
    `webOrigins: http://localhost:4200`. Lo usa el frontend.
  - `ms-auth`, `ms-clientes`, `ms-vehiculos`, `ms-alquileres-v`, `ms-inmuebles`,
    `ms-arrendamientos`, `ms-pagos`, `ms-config` → **confidenciales** (bearer-only style, service
    accounts) con `secret`. Los usan los microservicios para validar el JWT (OIDC).
- **Usuario semilla de prueba:** 1 usuario `admin.demo` con rol `super_admin` para los smoke tests
  (marcado como dato `[DEMO]`, reversible).
- **Mapping de roles:** los roles de realm viajan en `realm_access.roles` del JWT (lo que Quarkus
  `@RolesAllowed` espera). Claims relevantes: `sub`, `email`, `given_name`, `family_name`.

## 7. Frontend — scaffold `rental-web` + `core/auth`

- **Proyecto:** Angular 21 standalone, SCSS, routing, Angular Material, NgRx (store raíz vacío),
  ESLint + Prettier.
- **Estructura creada (de project-spec §4.3):** `core/auth/`, `core/http/`, `core/models/`,
  `core/services/`, `shared/`, `features/` (vacío salvo una ruta protegida de prueba), `environments/`.
- **`core/auth`:**
  - `keycloak.service.ts` — `init()` con keycloak-angular/keycloak-js; login/logout; expone token y
    roles del usuario.
  - `auth.guard.ts` — protege rutas; redirige a login si no hay sesión.
  - `auth.interceptor.ts` — adjunta `Authorization: Bearer <token>` a cada request HTTP.
  - `api-error.interceptor.ts` — manejo central de errores de API (formato `{status,error,timestamp}`).
- **`app.config.ts`:** `provideRouter`, `provideHttpClient(withInterceptors(...))`, `provideStore`,
  `provideAnimations`, inicialización de Keycloak (APP_INITIALIZER).
- **`environments/environment.ts`:** `keycloak.url=http://localhost:8080`, `realm=alquileres`,
  `clientId=rental-web`, `apiBaseUrl` (vía Traefik `http://localhost`).
- **Shell mínimo:** toolbar con nombre de usuario + botón logout, y una ruta `/inicio` protegida por
  `authGuard` que muestra los roles del JWT (sirve como smoke E2E de auth).

| Pieza | Uso |
|---|---|
| `keycloak.service` | login/logout, token, roles |
| `auth.guard` | proteger `/inicio` (y futuras rutas) |
| `auth.interceptor` | inyectar JWT en llamadas a la API vía Traefik |
| ruta `/inicio` | smoke E2E: usuario logueado ve sus roles |

## 8. Plan de pruebas (línea base acumulada = 5/5)

> Infra no tiene tests JPA/REST; su verificación son **smoke checks de plataforma** + build del
> frontend. Se define la línea base en **5** (los siguientes módulos suman sobre esto).

**Backend / plataforma (smoke checks, script reproducible):**
1. `postgres` queda `healthy` y existen las **11** bases de datos (`\l` lista las `db_*`).
2. Keycloak responde y el realm `alquileres` es accesible (well-known OIDC config 200).
3. RabbitMQ Management UI responde 200 y el broker acepta conexión AMQP.
4. MinIO `/minio/health/ready` = 200 y consola accesible.
5. Traefik dashboard responde 200 (gateway arriba).

**Frontend:**
- `ng build` de `rental-web` sin errores; `ng lint` limpio.
- Test Jasmine básico de `keycloak.service`/`auth.guard` (se contabiliza en la suite del front).

**Smoke E2E del módulo (manual, documentado):**
- `docker compose up -d` → esperar healthy → `ng serve` → abrir `http://localhost:4200` →
  redirige a Keycloak → login con `admin.demo` → vuelve a `/inicio` → se muestran los roles del JWT.
- Probar: sesión válida (caso feliz), acceso a `/inicio` sin login (redirige a Keycloak),
  logout (limpia sesión).

**Conteo acumulado esperado:** 0 → **5/5** al cerrar el módulo.

## 9. Definition of Done del módulo

- [x] Estructura de monorepo creada (`backend/`, `frontend/`, `infrastructure/`).
- [x] `docker-compose.yml` con postgres, pgadmin, keycloak, rabbitmq, minio, traefik + red + volúmenes + healthchecks.
- [x] `.env.example` completo; `.env` ignorado.
- [x] `infrastructure/postgres/init-databases.sql` crea las 11 DBs.
- [x] `infrastructure/keycloak/realm-export.json` (realm, roles, clients, usuario demo).
- [x] `infrastructure/traefik/{traefik.yml,dynamic.yml}` y `infrastructure/rabbitmq/rabbitmq.conf`.
- [x] `frontend/rental-web` scaffold + `core/auth` (service, guard, interceptors) + shell + environments.
- [x] `docker compose up -d` deja los 6 servicios `healthy`/arriba; los 5 smoke checks pasan.
- [x] `ng build` (dev + prod) + `ng lint` limpios; tests front en verde (5/5, vitest).
- [x] Smoke E2E de login verificado a nivel protocolo (token de `admin.demo` con rol `super_admin`).
- [ ] `tasks.md` (A y B), `PROGRESS.md`, issue #1 y `lessons.md` actualizados; tag `v0.00-modulo-infra` (al cerrar en GATE 2).

### Verificación realizada (2026-06-16)
- **Plataforma 5/5** (`infrastructure/smoke-checks.ps1`): Postgres con 11 bases `db_*`; Keycloak realm
  `alquileres` (OIDC well-known 200); RabbitMQ UI 200; MinIO health 200 + 4 buckets; Traefik dashboard 200.
- **Frontend:** `ng build` dev y prod OK (prod 382 kB inicial); `ng lint` limpio; **5/5 tests** (vitest)
  — `App` (2) y `KeycloakService` (3).
- **Auth E2E (protocolo):** token `password` grant para `admin.demo` vía client `rental-web`; el JWT
  contiene `realm_access.roles = [super_admin]`. Pendiente: prueba manual en navegador (login → /inicio).
- **Divergencias vs spec global:** PostgreSQL en host 5433 / password `1234`; runner de tests del
  front es **vitest** (default de Angular 21), no Karma/Jasmine; auth con **keycloak-js** directo
  (keycloak-angular no necesario) por compatibilidad con Angular 21.

## 10. Decisiones y preguntas abiertas

**Supuestos / decisiones tomadas (resuelven vacíos del spec global):**
- **Creación de tablas diferida a cada módulo.** Infra solo crea bases vacías. Cada microservicio
  gestionará su DDL. _Propuesta:_ usar **Flyway** por servicio (`db/migration/Vx__*.sql`) con
  `hibernate-orm.database.generation=validate` (como en project-spec §5.2), tomando el DDL de
  `docs/schema_full.sql` dividido por servicio. Alternativa: `generation=update` solo en dev.
- **Extensiones `uuid-ossp`/`pgcrypto` por base** (no en `postgres`), creadas por el primer módulo
  que las use, o en la primera migración Flyway de cada servicio.
- **`rental-web` como client público con PKCE**; microservicios como clients confidenciales con
  secret vía `.env`.
- **Versiones de imágenes** ancladas según project-spec §8 (postgres:15-alpine, keycloak:24.0,
  rabbitmq:3.13-management-alpine, traefik:3.0, minio, pgadmin4).
- **Angular 21** con componentes standalone (sin NgModules) y NgRx store raíz vacío (los features
  añadirán sus slices).

**Decisiones resueltas en GATE 1 (2026-06-16):**
1. **DDL de tablas:** ✅ **Flyway por microservicio** con `generation=validate`. El DDL de cada
   servicio se deriva de `docs/schema_full.sql`. Infra solo crea las bases vacías.
2. **PostgreSQL:** ✅ host **5433** (corregido desde 5432 por choque con el PG local), contraseña **`1234`**.
3. **Enrutamiento:** ✅ **Traefik** expone `/api/v1/*` por microservicio; el frontend usa un solo
   origen (`http://localhost`). Cada módulo añade su router Traefik al entrar.
4. **MinIO:** ✅ infra crea los buckets base `contratos`, `recibos`, `imagenes`, `documentos`.
5. **Keycloak:** ✅ `start-dev --import-realm` (suficiente para el alcance académico; el realm
   `alquileres` se importa desde `realm-export.json`). Keycloak usa la base `db_keycloak`.

**Preguntas abiertas pendientes:** ninguna.
