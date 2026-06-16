# Módulo 03 — Clientes

> Spec de desarrollo. Se aprueba en **GATE 1** antes de codear.
> Estado actual: 🟠 SPEC EN REVISIÓN · Backend: `ms-clientes` (puerto 8082, BD `db_clientes`) ·
> Frontend: `features/clientes`
>
> Primera entidad de negocio "rica": clientes con documentos adjuntos, historial de estado y lista
> negra. Es el **primer módulo que consume `ms-auth`** (resolver el agente que registra).

---

## 1. Objetivo y alcance

**Qué resuelve:** gestión integral de clientes (personas que alquilan vehículos o arriendan
inmuebles): alta/edición, documentos, cambios de estado con historial y lista negra.

**Entra (in scope):**
- `ms-clientes` con entidades `Cliente`, `DocumentoCliente`, `HistorialEstadoCliente` + enums
  `TipoDocumento`, `EstadoCliente`.
- API `/api/v1/clientes` (CRUD + búsqueda paginada + filtros) y subrecursos
  `/api/v1/clientes/{id}/documentos` y acciones de estado / lista negra.
- Resolución del **agente que registra** (`creado_por`, `verificado_por`, `cambiado_por`) vía
  `ms-auth` (ver §10, decisión de diseño).
- Historial automático en cada cambio de estado.
- Frontend `features/clientes`: lista con búsqueda/filtros, alta/edición (form reactivo), detalle
  (datos + documentos + historial), acciones de estado/lista negra; UI gateada con `*appHasPermiso`.
- Tests backend (`@QuarkusTest` + `@TestSecurity`) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- Validación de que `lista_negra` bloquea alquileres/arrendamientos — eso se aplica en M05/M07
  (que consultarán a `ms-clientes`); aquí solo se expone el flag y la acción.
- (Según decisión §10) carga real de archivos a MinIO: por defecto los documentos guardan
  `archivo_url` como metadato; el upload multipart a MinIO puede entrar como sub-bloque/post-MVP.

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_clientes`, Keycloak, Traefik, shell + `core/auth` (directiva de permisos) |
| Módulo 02 — Auth | **REST Client** a `/api/v1/auth/usuarios/me` para resolver `usuarios.id` del agente |

- **REST Clients que define:** `MsAuthClient` (`@RegisterRestClient`) → `GET /api/v1/auth/usuarios/me`,
  con **propagación del token** del request entrante.
- **Es consumido por (futuro):** M05 (alquileres) y M07 (arrendamientos) consultarán cliente +
  lista_negra; M08 (pagos) referenciará `cliente_id`.
- **Eventos:** ninguno en este módulo (posible `cliente.lista_negra` hacia notificaciones — post-MVP).

## 3. Modelo de datos del módulo

**Tablas propias** (BD `db_clientes`, Flyway `V1__init_clientes.sql`):
`clientes`, `documentos_cliente`, `historial_estado_cliente`.

- **Enums:** `tipo_documento` (`ci|pasaporte|ruc|otro`), `estado_cliente` (`activo|inactivo|lista_negra`).
  Se crean como `CREATE TYPE` y se mapean con `@Enumerated(EnumType.STRING)` + columnDefinition.
- **`Cliente`** (PanacheEntityBase, UUID): nombre, apellido, email (único, nullable), telefono,
  celular, nroDocumento (único, NOT NULL), tipoDocumento, fechaNacimiento, direccion, ciudad,
  departamento, pais (default Bolivia), referencia, estado (default activo), listaNegra (default
  false), motivoListaNegra, notasInternas, creadoPor (UUID, ref. lógica a usuarios), createdAt, updatedAt.
- **`DocumentoCliente`**: clienteId (FK), tipoDoc, descripcion, archivoUrl (NOT NULL), fechaEmision,
  fechaVencimiento, verificado (default false), verificadoPor (UUID), verificadoAt, createdAt.
- **`HistorialEstadoCliente`**: clienteId (FK), estadoAnt (nullable), estadoNuevo, motivo, cambiadoPor (UUID), createdAt.
- **Enum PG ↔ Java:** se usará el patrón de `columnDefinition` + `@JdbcType(PostgreSQLEnumJdbcType)` o,
  para evitar fricción de casteo, columnas `VARCHAR` con `@Enumerated(STRING)` (ver §10).

## 4. Contrato de API

> Prefijo: `/api/v1/clientes`. JWT requerido. Paginación estándar.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/clientes` | autenticado | `?page&size&estado&q` | `Page<ClienteResponse>` | 200 |
| GET | `/api/v1/clientes/{id}` | autenticado | — | `ClienteDetalleResponse` | 200/404 |
| POST | `/api/v1/clientes` | admin, super_admin, agente_vehiculos, agente_inmuebles | `ClienteRequest` | `ClienteResponse` | 201/400/403/409 |
| PUT | `/api/v1/clientes/{id}` | admin, super_admin, agente_vehiculos, agente_inmuebles | `ClienteRequest` | `ClienteResponse` | 200/400/404 |
| DELETE | `/api/v1/clientes/{id}` | admin, super_admin | — (desactiva, soft) | — | 204/404 |
| PATCH | `/api/v1/clientes/{id}/lista-negra` | admin, super_admin | `ListaNegraRequest{enLista,motivo}` | `ClienteResponse` | 200/404 |
| GET | `/api/v1/clientes/{id}/documentos` | autenticado | — | `List<DocumentoResponse>` | 200 |
| POST | `/api/v1/clientes/{id}/documentos` | admin, super_admin, agente_* | `DocumentoRequest` | `DocumentoResponse` | 201/400 |
| GET | `/api/v1/clientes/{id}/historial` | autenticado | — | `List<HistorialResponse>` | 200 |

- **Validaciones:** `nroDocumento` `@NotBlank`; `nombre`/`apellido` `@NotBlank`; `email` `@Email`
  (opcional); `tipoDocumento` `@NotNull`. `nroDocumento` y `email` únicos → 409.
- **Búsqueda `q`:** filtra por nombre/apellido/nro_documento (LIKE, case-insensitive).
- **Errores:** formato `{status,error,timestamp}`.

## 5. Reglas de negocio

1. **Unicidad:** `nro_documento` único (obligatorio) y `email` único (si se informa). Duplicado → 409.
2. **`creado_por`:** se resuelve el `usuarios.id` del agente autenticado vía `ms-auth` (REST client con
   token propagado). Si no se puede resolver, queda `null` (no bloquea el alta).
3. **Cambios de estado → historial:** toda transición de `estado` crea una fila en
   `historial_estado_cliente` (estado_ant, estado_nuevo, motivo, cambiado_por).
4. **Lista negra:** `PATCH .../lista-negra {enLista:true, motivo}` ⇒ `lista_negra=true`,
   `estado='lista_negra'`, `motivo_lista_negra=motivo`, + historial. `{enLista:false}` ⇒
   `lista_negra=false`, `estado='activo'`, + historial. Motivo obligatorio al activar.
5. **DELETE = baja lógica:** marca `estado='inactivo'` (no borra). + historial.
6. **Documentos:** `archivo_url` requerido; `verificado` por defecto false; verificar registra
   `verificado_por`/`verificado_at` (acción de admin) — _verificación de documento es opcional en MVP_.

## 6. Mensajería (RabbitMQ)

No aplica en MVP. (Posible `cliente.lista_negra` → notificaciones/auditoría como post-MVP.)

## 7. Frontend (`features/clientes`)

- **Ruta (lazy):** `/clientes` (+ `/clientes/:id` detalle), `authGuard`. Enlace en el shell.
- **Componentes (standalone):**
  - `ClientesList`: tabla paginada (nombre, documento, ciudad, estado, lista negra) + buscador (`q`)
    + filtro por estado. Botón "Nuevo" gateado con `*appHasPermiso="'clientes:crear'"`.
  - `ClienteForm` (diálogo o página): form reactivo con validación equivalente al backend.
  - `ClienteDetalle`: datos + pestañas/secciones de **documentos** e **historial**; acciones
    Editar (`clientes:editar`), Dar de baja (`clientes:eliminar`), Lista negra (admin).
- **Estado NgRx `clientes`:** actions/reducer/effects/selectors (load lista con filtros, crear,
  actualizar, detalle, lista-negra).
- **Servicio HTTP `ClientesService`** mapeando cada endpoint. Errores por snackbar.

| Endpoint | Uso en UI |
|---|---|
| `GET /clientes` | tabla con búsqueda/filtro |
| `POST/PUT /clientes` | alta/edición |
| `GET /clientes/{id}` (+documentos/historial) | detalle |
| `PATCH .../lista-negra` | acción lista negra |

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`; `MsAuthClient` mockeado con `@InjectMock`):**
1. `GET /clientes` (paginado) → 200; con `q`/`estado` filtra.
2. `GET /clientes/{id}` existente/inexistente → 200/404.
3. `POST` válido (admin/agente) → 201; persiste `creado_por` resuelto (mock ms-auth).
4. `POST` `nro_documento` duplicado → 409; inválido → 400.
5. `POST`/`PUT` con rol sin permiso (p. ej. `supervisor`) → 403.
6. `PATCH lista-negra {true,motivo}` → estado `lista_negra`, flag true, + historial; `{false}` → activo.
7. `DELETE` → estado `inactivo` (no borra) + historial.
8. `POST documentos` → 201; `GET documentos`/`historial` → listas.
- **Unitarios:** generación de historial; regla de lista negra (motivo obligatorio); búsqueda.

**Frontend (vitest):** `ClientesService` (HTTP), `ClientesList` (MockStore: render + filtro), directiva
de permisos ocultando "Nuevo" para `supervisor`.

**Smoke E2E (UI → API → DB con JWT real):** login `admin.demo` → `/clientes` → crear cliente
`[DEMO]` → aparece en la lista → abrir detalle → ponerlo en lista negra (motivo) → estado refleja
`lista_negra` e historial registra el cambio (verificar en `db_clientes`). Probar 403 (rol sin permiso).

**Conteo acumulado esperado:** ~38 actuales → +~12 backend +~6 front → **suite ≈ 56** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [ ] Estructura `com.rental.clientes`; entidades + enums; Flyway `V1__init_clientes.sql` (3 tablas, enums, índices).
- [ ] Repositorios; `ClienteService`/`DocumentoService` con reglas §5; `MsAuthClient` (REST, token propagado).
- [ ] Resources `/api/v1/clientes...` con `@RolesAllowed`, OpenAPI, paginación + búsqueda.
- [ ] DTOs validados + responses; mappers; patrón de errores + `PageResponse`.
- [ ] `application.properties` (8082, `db_clientes`, OIDC `ms-clientes`, Flyway, REST client ms-auth), `Dockerfile`, compose + Traefik `/api/v1/clientes`.
- [ ] `mvn test` verde; levanta en Docker.

### Frontend
- [ ] `features/clientes` (lista + form + detalle con documentos/historial), ruta lazy + guard, enlace en shell.
- [ ] `ClientesService` + slice NgRx; permisos con `*appHasPermiso`; errores por snackbar.
- [ ] `ng build` + `ng lint` limpios; tests vitest en verde.

### Integración
- [ ] Smoke E2E (crear cliente → lista negra → historial), con `creado_por` resuelto desde ms-auth.
- [ ] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #4 y `lessons.md` actualizados.

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **Mapeo de enums PG:** usar columnas **`VARCHAR` + `@Enumerated(STRING)`** en las tablas de este
  servicio (en vez de los tipos `CREATE TYPE` del schema global) para evitar el casteo PG enum↔JDBC.
  Alternativa: usar los tipos enum nativos con `PostgreSQLEnumJdbcType`.
- **Baja lógica** (DELETE = `estado=inactivo`), nunca borrado físico.
- **`creado_por` vía REST a ms-auth** con propagación de token (introduce el patrón inter-servicio).

**Preguntas para el humano:**
1. **Resolución de `creado_por`:** ¿implemento el **REST Client a ms-auth** con propagación de token
   (recomendado — es el patrón inter-servicio que pide el proyecto) o, para simplificar, guardo el
   `keycloak_sub` directamente como en M01 (interim, sin llamada extra)?
2. **Documentos del cliente:** ¿**metadato `archivo_url`** (string) en este módulo y el upload real a
   **MinIO** como sub-bloque/post-MVP (recomendado, mantiene el módulo acotado), o implemento ya el
   upload multipart a MinIO?
3. **Enums:** ¿`VARCHAR + @Enumerated(STRING)` (recomendado, sin fricción) o tipos `CREATE TYPE`
   nativos de PostgreSQL?
