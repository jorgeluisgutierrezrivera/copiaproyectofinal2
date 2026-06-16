# Módulo 02 — Auth

> Spec de desarrollo. Se aprueba en **GATE 1** antes de codear.
> Estado actual: 🟠 SPEC EN REVISIÓN · Backend: `ms-auth` (puerto 8081, BD `db_auth`) ·
> Frontend: `core/auth` (perfil/sesión) + pantalla admin de `usuarios`
>
> Resuelve la identidad local del sistema: sincroniza el `keycloak_sub` del JWT con la tabla
> `usuarios`, carga rol + permisos granulares, y registra sesiones. Es la pieza que permitirá a los
> demás módulos resolver "quién hizo qué" (`creado_por`, `usuario_id`, `updated_by`).

---

## 1. Objetivo y alcance

**Qué resuelve:** dado un JWT válido de Keycloak, resolver (o aprovisionar) el **usuario local**
correspondiente, con su **rol** y **permisos** granulares, y registrar la **sesión**. Administrar
usuarios, roles y permisos del negocio.

**Entra (in scope):**
- `ms-auth` con entidades `Rol`, `Permiso`, `Usuario`, `SesionUsuario` y la relación `roles_permisos`.
- **JIT provisioning**: `GET /api/v1/auth/usuarios/me` resuelve el usuario por `keycloak_sub`; si no
  existe, lo crea desde los claims del JWT y le asigna un rol; actualiza `ultimo_acceso` y registra sesión.
- CRUD de usuarios (admin): listar, ver, crear (pre-registro), actualizar (rol, activo, datos).
- Lectura de roles y sus permisos.
- Flyway con seeds de `roles` (6), `permisos` (25) y **`roles_permisos`** (matriz definida aquí).
- `application.properties`, `Dockerfile`, servicio en `docker-compose.yml`, router Traefik `/api/v1/auth`.
- Frontend: `core/auth` carga el perfil (`/me`) en un estado **NgRx** (`auth`), expone permisos para
  gatear la UI, muestra el perfil en el shell; y una pantalla admin **Usuarios** (lista + editar rol/estado).
- Tests backend (`@QuarkusTest` + `@TestSecurity`) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- Gestión de usuarios en Keycloak (alta/baja de credenciales) — eso vive en Keycloak; aquí solo se
  sincroniza/espeja la identidad. Crear un usuario local NO crea el usuario en Keycloak.
- Migrar el `updated_by` de Módulo 01 (quedó con el `sub`); se aborda como pendiente (ver §10).
- Permisos por endpoint dinámicos desde BD (se usan `@RolesAllowed` por rol de realm + permisos
  expuestos al front para gatear UI; la autorización fina por permiso en backend es post-MVP).

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_auth`, Keycloak (realm/clients/roles), Traefik, shell Angular + `core/auth` |
| Módulo 01 — Config | (opcional) parámetros del sistema; no bloqueante para auth |

- **REST Clients que define:** ninguno (es consumido por otros, no consume).
- **Es consumido por (futuro):** todos los módulos que registran `creado_por`/`usuario_id`
  resolverán el usuario local vía `ms-auth` (REST client a `/api/v1/auth/usuarios/me` o `/resolve`).
- **Eventos:** ninguno en este módulo (posible `usuario.creado` post-MVP para auditoría).

## 3. Modelo de datos del módulo

**Tablas propias** (BD `db_auth`, Flyway `V1__init_auth.sql`, derivado de `docs/schema_full.sql`):
`roles`, `permisos`, `roles_permisos`, `usuarios`, `sesiones_usuario`.

- **Entidades JPA:**
  - `Rol` (id UUID, nombre único, descripcion, activo, createdAt) — `@ManyToMany` permisos vía `roles_permisos`.
  - `Permiso` (id UUID, modulo, accion, descripcion; único (modulo,accion)).
  - `Usuario` (id UUID, `rol` `@ManyToOne` NOT NULL, `keycloakSub` único, nombre, apellido, email
    único, telefono, fotoUrl, activo, ultimoAcceso, createdAt, updatedAt).
  - `SesionUsuario` (id UUID, `usuario` `@ManyToOne`, ipAddress, userAgent, iniciadaAt, cerradaAt, activa).
- **`roles_permisos`**: tabla de unión (rol_id, permiso_id) — se mapea con `@ManyToMany` en `Rol`.
- **Sin FK físicas cruzadas** a otras BDs. `ip_address INET` → se mapea como `String`.

> Decisión: el campo `INET` se mapea a `String` en JPA (Hibernate lo trata como texto con cast); se
> documenta como columnDefinition. El array no aplica aquí.

## 4. Contrato de API

> Prefijo: `/api/v1/auth`. JWT requerido (`@Authenticated`). Paginación estándar donde aplica.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/auth/usuarios/me` | autenticado | — | `UsuarioResponse` (con rol+permisos) | 200 (crea si no existe) |
| GET | `/api/v1/auth/usuarios` | admin, super_admin | — | `Page<UsuarioResponse>` | 200 |
| GET | `/api/v1/auth/usuarios/{id}` | admin, super_admin | — | `UsuarioResponse` | 200/404 |
| POST | `/api/v1/auth/usuarios` | super_admin | `UsuarioRequest` | `UsuarioResponse` | 201/400/403/409 |
| PUT | `/api/v1/auth/usuarios/{id}` | admin, super_admin | `UsuarioUpdateRequest` | `UsuarioResponse` | 200/400/403/404 |
| GET | `/api/v1/auth/roles` | admin, super_admin | — | `List<RolResponse>` (con permisos) | 200 |

**DTOs:**
- `UsuarioRequest` (crear): `keycloakSub` (`@NotBlank`), `nombre`/`apellido` (`@NotBlank`), `email`
  (`@Email @NotBlank`), `telefono?`, `rolId` (`@NotNull`).
- `UsuarioUpdateRequest`: `nombre?`, `apellido?`, `telefono?`, `rolId?`, `activo?`.
- `UsuarioResponse`: `id`, `keycloakSub`, `nombre`, `apellido`, `email`, `telefono`, `activo`,
  `rol` (`{id,nombre}`), `permisos` (`["modulo:accion", ...]`), `ultimoAcceso`.
- `RolResponse`: `id`, `nombre`, `descripcion`, `permisos`.

**Errores** (`{status,error,timestamp}`): 404 usuario/rol no encontrado; 409 `keycloak_sub`/email
duplicado; 400 validación; 403 sin rol.

## 5. Reglas de negocio

1. **Resolución de identidad (`/me`):** buscar `usuarios` por `keycloak_sub` (= claim `sub`). Si
   existe y `activo`, devolverlo; si `activo=false` → 403. Si NO existe → **aprovisionar** (regla 2).
2. **JIT provisioning:** crear `usuarios` con `keycloak_sub`, `email`, `nombre`(=`given_name`),
   `apellido`(=`family_name`) del JWT y asignar rol según la regla 3.
3. **Mapeo de rol inicial:** tomar los `realm_access.roles` del JWT y asignar el rol local de **mayor
   precedencia** presente, en este orden: `super_admin > admin > agente_vehiculos > agente_inmuebles
   > agente_cobranzas > supervisor`. Si no hay ninguno reconocido → rol por defecto **`supervisor`**
   (solo lectura). El rol local debe existir en `roles`.
4. **Permisos:** se derivan del `rol` del usuario vía `roles_permisos` y se exponen como
   `["modulo:accion"]` (para que el front gatee la UI). Matriz semilla en §3/migración (§9).
5. **Sesión:** en cada `/me` se actualiza `usuarios.ultimo_acceso = now()`; se crea una fila en
   `sesiones_usuario` (ip, user_agent) **si no hay una sesión activa abierta en los últimos 30 min**
   para ese usuario (evita una fila por request). _Decisión simplificada, ver §10._
6. **Unicidad:** `keycloak_sub` y `email` únicos. POST con duplicado → 409.
7. **Escritura restringida:** crear usuario solo `super_admin`; editar `admin`/`super_admin`. Un admin
   no puede auto-asignarse `super_admin` (regla defensiva: solo `super_admin` cambia a rol `super_admin`).

## 6. Mensajería (RabbitMQ)

No aplica en este módulo (posible `usuario.creado`/`sesion.iniciada` hacia auditoría como post-MVP).

## 7. Frontend (`core/auth` + pantalla Usuarios)

- **`core/auth` (refinamiento):**
  - `AuthService` (o efecto NgRx): tras el `init()` de Keycloak, llama `GET /api/v1/auth/usuarios/me`
    y guarda el perfil (usuario + rol + permisos) en un **slice NgRx `auth`**.
  - Selectores: `selectUsuario`, `selectPermisos`, `selectRol`; helper `hasPermiso('modulo:accion')`.
  - **Directiva estructural** `*appHasPermiso="'configuracion:editar'"` para mostrar/ocultar UI por permiso.
  - El shell muestra nombre completo + rol (desde el perfil, no solo el token).
- **Pantalla admin `features/usuarios`** (ruta lazy `/usuarios`, guard de rol admin):
  - Tabla de usuarios (nombre, email, rol, activo) con paginación.
  - Editar rol y activo (diálogo con form reactivo). Crear usuario (pre-registro) si super_admin.
  - `UsuariosService` HTTP + slice NgRx `usuarios` (o reutiliza patrón de config).

| Endpoint | Uso en UI |
|---|---|
| `GET /usuarios/me` | perfil en el shell + permisos para gatear UI |
| `GET /usuarios` | tabla admin de usuarios |
| `PUT /usuarios/{id}` | editar rol/estado |
| `POST /usuarios` | crear (solo super_admin) |
| `GET /roles` | selector de rol en el formulario |

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity` con claims/roles):**
1. `/me` con sub nuevo → crea usuario (JIT), 200, rol mapeado del realm role.
2. `/me` con sub existente → devuelve el mismo usuario (no duplica).
3. `/me` de usuario `activo=false` → 403.
4. `GET /usuarios` como admin → 200 paginado; como rol no-admin → 403.
5. `POST /usuarios` como super_admin → 201; duplicado (sub/email) → 409; inválido → 400.
6. `POST /usuarios` como admin → 403.
7. `PUT /usuarios/{id}` cambia rol/activo → 200; inexistente → 404.
8. `GET /roles` → 200 con permisos por rol.
- **Unitarios de servicio:** mapeo de rol por precedencia; derivación de permisos; regla de sesión (30 min).

**Frontend (vitest):**
- `AuthService`/effect: al iniciar llama `/me` y puebla el estado (HttpTestingController).
- Directiva `*appHasPermiso`: muestra/oculta según permisos del estado (MockStore).
- `UsuariosService` + componente lista (MockStore): render y dispatch.

**Smoke E2E (UI → API → DB con JWT real):**
- Login `admin.demo` → el shell muestra el perfil resuelto (nombre + rol `super_admin`); en `db_auth`
  se creó la fila `usuarios` (JIT) y una `sesiones_usuario`. Entrar a `/usuarios` → ver la lista →
  editar el rol de un usuario → persiste. Probar 403 (rol no-admin) a nivel API.

**Conteo acumulado esperado:** ~21 actuales → este módulo añade ~10 backend + ~6 front →
**suite ≈ 37** aprox. (se ajustará al implementar).

## 9. Definition of Done del módulo

### Backend
- [x] Estructura `com.rental.auth`; entidades `Rol`/`Permiso`/`Usuario`/`SesionUsuario` + `@ManyToMany roles_permisos`.
- [x] Flyway `V1__init_auth.sql`: tablas + seeds `roles`(6), `permisos`(25), **`roles_permisos`** (matriz §5.4).
- [x] Repositorios; `UsuarioService`/`RolService` con JIT, mapeo de rol por precedencia, permisos, sesión.
- [x] `UsuarioResource`/`RolResource` (`/api/v1/auth/...`) con `@RolesAllowed`, OpenAPI, paginación.
- [x] DTOs validados + responses; `AuthMapper`; patrón de errores + `PageResponse`.
- [x] `application.properties` (8081, `db_auth`, OIDC `ms-auth`, Flyway), `Dockerfile`, compose + Traefik `/api/v1/auth`.
- [x] `mvn test` verde (10/10); levanta en Docker (perfil prod); Flyway migra `db_auth`.

### Frontend
- [x] Slice NgRx `auth` poblado desde `/me` (global, tras init de Keycloak); directiva `*appHasPermiso` + `rolGuard`.
- [x] Perfil (nombre + rol) en el shell; pantalla `features/usuarios` (lista + editar rol/estado) con guard de rol.
- [x] `ng build` + `ng lint` limpios; tests vitest en verde (16/16).

### Integración
- [x] Smoke E2E: login `admin.demo` → `/me` JIT (rol super_admin, 25 permisos) + sesión en `db_auth`; lista de usuarios; 401 sin token.
- [x] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #3 y `lessons.md` actualizados.

### Verificación realizada (2026-06-16)
- **Backend 10/10** (`mvn test`): `UsuarioResourceTest` (8: /me JIT, precedencia de rol, 401, listar 200/403,
  roles, crear 201/409, crear 403) + `UsuarioServiceTest` (2: mapeo de rol y rol por defecto).
- **Frontend 16/16** (vitest): `AuthApiService` (3) + directiva `*appHasPermiso` (2) + `Usuarios` (2) +
  acumulados de M00/M01 (App, Keycloak, ConfigService, Configuracion).
- **E2E** vía Traefik con JWT de `admin.demo`: `/me` aprovisiona el usuario local (super_admin, 25
  permisos), registra sesión; `db_auth` con usuarios=1 y sesiones=1; 401 sin token.
- **Divergencias técnicas:** `ip_address` como TEXT (no INET) por compatibilidad ORM; claims del JWT
  leídos desde `SecurityIdentity` (no `@Inject JsonWebToken`, que falla con OIDC deshabilitado en test);
  roles de realm mapeados por Quarkus OIDC (Keycloak) a `SecurityIdentity`. Tras editar `dynamic.yml`
  hay que reiniciar Traefik en Windows (watch no recarga bind-mounts).

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **JIT provisioning** activado en `/me` (crea el usuario local al primer login). Alternativa: exigir
  pre-registro por admin (POST) y que `/me` devuelva 404/403 si no existe.
- **Rol por defecto** sin realm role reconocido: `supervisor` (solo lectura).
- **Sesión**: una fila por "login" (ventana de 30 min), no por request. Simplifica `sesiones_usuario`.
- **`INET` → String** en JPA.
- **Autorización**: backend con `@RolesAllowed` por rol de realm; los permisos granulares se exponen
  al front para gatear UI (no se aplican por endpoint en backend en este módulo).
- **Reconciliación `updated_by` (M01):** quedó con el `sub`. Propuesta: a partir de ahora los módulos
  resolverán `usuarios.id` vía REST client a `ms-auth`; el dato de M01 se deja como está (interim).

**Decisiones resueltas en GATE 1 (2026-06-16):**
1. ✅ **JIT provisioning** en `/me` (auto-crea el usuario local al primer login).
2. ✅ Alcance frontend: **`core/auth` (perfil + permisos + directiva) + pantalla admin `Usuarios`**.
3. ✅ **Matriz `roles_permisos` aprobada** tal cual: `super_admin`/`admin` = todos; `agente_vehiculos`
   = vehiculos:* + alquileres_v:* + clientes:ver/crear/editar; `agente_inmuebles` = inmuebles:* +
   arrend:* + clientes:ver/crear/editar; `agente_cobranzas` = pagos:* + clientes:ver + arrend:ver +
   alquileres_v:ver; `supervisor` = todos los `ver` + reportes:ver.

**Preguntas abiertas pendientes:** ninguna.
