# Módulo 10 — Auditoría

> Spec de desarrollo. Se aprueba en **GATE 1** antes de codear.
> Estado actual: 🟠 SPEC EN REVISIÓN · Backend: `ms-auditoria` (puerto 8089, BD `db_audit`) ·
> Frontend: `features/auditoria`
>
> Registro central de auditoría (quién hizo qué, cuándo, sobre qué registro), con `datos_ant`/`datos_nuevo`
> en JSONB. API-driven en el MVP (los servicios podrán publicar eventos a futuro). Reutiliza el patrón de
> los módulos previos (enums/valores VARCHAR, errores, paginación, gateo por rol).

---

## 1. Objetivo y alcance

**Qué resuelve:** una bitácora central e inmutable de acciones del sistema: registrar entradas de auditoría
(tabla, registro, acción, datos antes/después, usuario, IP) y consultarlas con filtros y por línea de tiempo
de un registro.

**Entra (in scope):**
- `ms-auditoria` con entidad `Auditoria` (campos JSONB `datosAnt`/`datosNuevo`).
- API: registrar entrada, listar/detalle (filtros por tabla/usuario/acción/registro/rango de fechas),
  y **línea de tiempo** de un registro (`/registro/{tabla}/{id}`).
- **REST client** a `ms-auth` (token propagado) para el `usuario_id` del actor.
- Frontend `features/auditoria`: lista con filtros + detalle (muestra el diff `datos_ant`/`datos_nuevo`).
- Tests backend (`@QuarkusTest` + `@TestSecurity` + `@InjectMock`) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- **Auto-auditoría** de todos los microservicios (interceptores/eventos): es API-driven; el cableado
  automático (publicar a RabbitMQ o un filtro común) es post-MVP.
- Inmutabilidad forzada a nivel BD (triggers anti-update/delete): el servicio no expone editar/borrar; el
  endurecimiento por triggers es post-MVP.
- Retención/expiración de registros: post-MVP.

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_audit`, Keycloak, Traefik, shell + `core/auth` |
| Módulo 02 — Auth | Validación de JWT (OIDC). **REST client** a `ms-auth` (usuario actor). Cliente Keycloak `ms-auditoria` creado vía **API admin** (§10) |

- **REST Clients que define:** `MsAuthClient` (token propagado).
- **Es consumido por (futuro):** ninguno directo; M11 (dashboard) podría leer métricas de actividad.
- **Eventos:** ninguno en MVP (a futuro consumiría `*.creado/editado/eliminado` de los demás servicios).

## 3. Modelo de datos del módulo

**Tabla propia** (BD `db_audit`, Flyway `V1__init_audit.sql`): `auditoria`.

- **`Auditoria`**: usuarioId (opcional), tabla (NOT NULL), registroId (NOT NULL), accion (NOT NULL),
  datosAnt (JSONB), datosNuevo (JSONB), ipAddress, createdAt.
- **JSONB:** `datos_ant`/`datos_nuevo` se mapean con `@JdbcTypeCode(SqlTypes.JSON)` sobre `Map<String,Object>`.
- **`ip_address`:** se modela como `VARCHAR(45)` (IPv4/IPv6) en vez de `INET` para evitar el *cast* de
  Postgres desde la app (divergencia respecto a `schema_full.sql`, coherente con "enums como VARCHAR").
- **Sin seeds.**

## 4. Contrato de API

> Prefijo: `/api/v1/auditoria`. JWT requerido. Paginación estándar.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/auditoria` | ver* | `?page&size&tabla&usuarioId&accion&registroId&desde&hasta` | `Page<AuditoriaResponse>` | 200 |
| GET | `/api/v1/auditoria/{id}` | ver* | — | `AuditoriaResponse` | 200/404 |
| GET | `/api/v1/auditoria/registro/{tabla}/{registroId}` | ver* | — | `List<AuditoriaResponse>` | 200 |
| POST | `/api/v1/auditoria` | registrar** | `AuditoriaRequest` | `AuditoriaResponse` | 201/400 |

> *ver = `admin, super_admin, supervisor` · **registrar = `admin, super_admin`. Gateo **por roles**
> (no hay permiso `auditoria` en el seed — ver §10).

- **Validaciones:** `tabla` `@NotBlank`, `registroId` `@NotNull`, `accion` `@NotBlank`.
- **Errores:** formato `{status,error,timestamp}` (GlobalExceptionMapper + BusinessException).

## 5. Reglas de negocio

1. **Registrar:** crea una entrada con `created_at=ahora` y `usuario_id` = actor actual (vía `ms-auth`, si hay
   token de usuario; puede quedar nulo para acciones de sistema). `datos_ant`/`datos_nuevo` son JSON libres.
2. **Inmutable por contrato:** no hay endpoints de editar/borrar (solo alta + lectura).
3. **Filtros:** combinables por `tabla`, `usuario_id`, `accion`, `registro_id` y rango `desde`/`hasta`
   (sobre `created_at`); orden por fecha descendente.
4. **Línea de tiempo:** `/registro/{tabla}/{id}` devuelve todas las entradas de ese registro, cronológicas.

## 6. Mensajería (RabbitMQ)

No aplica en MVP (API-driven). A futuro, M10 consumirá eventos de dominio para auditar automáticamente.

## 7. Frontend (`features/auditoria`)

- **Rutas (lazy):** `/auditoria` (lista), `/auditoria/:id` (detalle), `authGuard` +
  `rolGuard('admin','super_admin','supervisor')`. Enlace en el shell (visible por rol).
- **Componentes:** `Auditoria` (tabla: fecha, usuario, tabla, registro, acción; filtros por tabla/acción/fecha),
  `AuditoriaDetalle` (cabecera + `datos_ant`/`datos_nuevo` formateados como JSON). Solo lectura.
- **Estado NgRx `auditoria`** + servicio HTTP. Gateo por **rol**; errores por snackbar.

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`; `MsAuthClient` `@InjectMock`):**
1. Registrar válido → 201 (usuario resuelto vía ms-auth); inválido (sin tabla) → 400; sin rol → 403; sin auth → 401.
2. Listar con filtros (tabla/accion/usuario/registro).
3. Línea de tiempo de un registro → entradas cronológicas.
4. `datos_ant`/`datos_nuevo` JSONB persisten y se devuelven como objeto.
5. Detalle 200/404.

**Frontend (vitest):** `AuditoriaService` (HTTP), `Auditoria` (MockStore: render + filtro).

**Smoke E2E (UI → API → DB):** login `admin.demo` → registrar 2 entradas de auditoría (con datos JSON) →
listar con filtro por tabla → ver línea de tiempo del registro → detalle muestra el diff; vía Traefik con token real.

**Conteo acumulado esperado:** 155 actuales → +~9 backend +~4 front → **suite ≈ 168** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [ ] Estructura `com.rental.auditoria`; entidad con JSONB (`@JdbcTypeCode(SqlTypes.JSON)`); Flyway `V1` (1 tabla, índices).
- [ ] Repositorio; `AuditoriaService` (reglas §5); `MsAuthClient` (token propagado).
- [ ] `AuditoriaResource` `/api/v1/auditoria...` con `@RolesAllowed`, OpenAPI, paginación + filtros + línea de tiempo.
- [ ] DTOs validados + responses; `AuditoriaMapper`; errores + `PageResponse`.
- [ ] `application.properties` (8089, `db_audit`, OIDC, REST client ms-auth), `Dockerfile`, compose + Traefik.
- [ ] Cliente Keycloak `ms-auditoria` creado vía API admin; `mvn test` verde; levanta en Docker.

### Frontend
- [ ] `features/auditoria` (lista con filtros + detalle con diff), rutas lazy + rolGuard, enlace en shell.
- [ ] `AuditoriaService` + slice NgRx; gateo por rol.
- [ ] `ng build` + `ng lint` limpios; tests vitest en verde.

### Integración
- [ ] Smoke E2E (registrar → listar/filtrar → línea de tiempo → detalle) vía Traefik.
- [ ] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #11 y `lessons.md` actualizados.

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **API-driven** (registrar + consultas); auto-auditoría por eventos/interceptores → post-MVP.
- **JSONB** para `datos_ant`/`datos_nuevo` (`@JdbcTypeCode(SqlTypes.JSON)` sobre `Map`); **`ip_address` VARCHAR(45)**.
- **Cliente Keycloak `ms-auditoria` por API admin** (mismo patrón que M09; `create-keycloak-client.ps1`).

**Preguntas abiertas (para GATE 1):**
- **A)** **Transporte:** ¿**API-driven** (registrar/consultar por API) ahora; **o** intentar **auto-auditoría**
  (eventos RabbitMQ / interceptor común) que requeriría re-tocar los módulos ya cerrados?
- **B)** **Autorización:** ¿gatear **por roles** (ver: admin/super_admin/supervisor; registrar: admin/super_admin;
  sin permiso nuevo); **o** añadir un permiso `auditoria:*` a `ms-auth` (migración V2)?
- **C)** **Línea de tiempo por registro:** ¿incluir el endpoint `/registro/{tabla}/{id}` ahora; **o** dejar
  solo la lista con filtros?
