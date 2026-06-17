# Módulo 04 — Vehículos

> Spec de desarrollo. Se aprueba en **GATE 1** antes de codear.
> Estado actual: 🟠 SPEC EN REVISIÓN · Backend: `ms-vehiculos` (puerto 8083, BD `db_vehiculos`) ·
> Frontend: `features/vehiculos`
>
> Gestión de la flota: categorías (tarifas), vehículos, imágenes y mantenimientos. Reutiliza el
> patrón de `ms-clientes` (REST a ms-auth con token propagado, enums VARCHAR, errores, paginación).

---

## 1. Objetivo y alcance

**Qué resuelve:** registro y administración de la flota de vehículos con sus **categorías** (que
definen tarifas), **imágenes**, **mantenimientos** y el **estado operativo** del vehículo
(`disponible`, `en_alquiler`, `en_mantenimiento`, `baja`).

**Entra (in scope):**
- `ms-vehiculos` con entidades `CategoriaVehiculo`, `Vehiculo`, `ImagenVehiculo`,
  `MantenimientoVehiculo` + enums `EstadoVehiculo`, `TipoMantenimiento`.
- API: categorías (CRUD), vehículos (CRUD + búsqueda/filtros), imágenes (metadato), mantenimientos
  (registro + cierre), y un endpoint de **cambio de estado** para que `ms-alquileres-v` (M05) lo consuma.
- `registrado_por` (mantenimientos) resuelto vía `ms-auth` (REST client, mismo patrón que M03).
- Regla de mantenimiento ↔ estado del vehículo (abrir mantenimiento ⇒ `en_mantenimiento`; cerrarlo ⇒ `disponible`).
- Frontend `features/vehiculos`: lista (filtros) + alta/edición + detalle (imágenes + mantenimientos),
  y gestión de categorías; UI gateada con `*appHasPermiso`.
- Tests backend (`@QuarkusTest` + `@TestSecurity`) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- Alquileres (reservas/contratos) → Módulo 05 (`ms-alquileres-v`). Aquí solo se expone el estado y un
  endpoint para cambiarlo.
- Upload real de imágenes a MinIO (decisión §10): por defecto metadato `url`.
- La regla "un solo alquiler activo por vehículo" se valida en M05 (que consulta a este servicio).

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_vehiculos`, Keycloak, Traefik, shell + `core/auth` |
| Módulo 02 — Auth | **REST Client** a `ms-auth` para `registrado_por` (mantenimientos) |
| Módulo 03 — Clientes | reutiliza patrón; sin dependencia funcional directa |

- **REST Clients que define:** `MsAuthClient` (igual que M03, token propagado).
- **Es consumido por (futuro):** M05 (alquileres) consultará vehículo + disponibilidad y cambiará su estado.
- **Eventos:** ninguno en MVP (posible `vehiculo.estado.cambiado` → post-MVP).

## 3. Modelo de datos del módulo

**Tablas propias** (BD `db_vehiculos`, Flyway `V1__init_vehiculos.sql`):
`categorias_vehiculo`, `vehiculos`, `imagenes_vehiculo`, `mantenimientos_vehiculo`.

- **Enums (VARCHAR + `@Enumerated`):** `estado_vehiculo` (`disponible|en_alquiler|en_mantenimiento|baja`),
  `tipo_mantenimiento` (`preventivo|correctivo|revision`).
- **`CategoriaVehiculo`**: nombre (único), descripcion, precioDia (NOT NULL), precioSemana, precioMes,
  deposito (def 0), kmLibreDia (def 200), costoKmExtra (def 0), pasajerosMax (def 5), activo, createdAt.
- **`Vehiculo`**: categoriaId (FK), marca, modelo, anio, placa (única), color, nroChasis (único),
  nroMotor, tipoCombustible, capacidadTanque, kilometrajeActual (def 0), estado (def disponible),
  imagenPrincipalUrl, ubicacionActual, notas, activo, createdAt, updatedAt.
- **`ImagenVehiculo`**: vehiculoId (FK), url, descripcion, orden, createdAt.
- **`MantenimientoVehiculo`**: vehiculoId (FK), tipo, descripcion, taller, fechaEntrada, fechaSalida,
  kmEntrada, costo, facturaUrl, registradoPor (UUID), createdAt.
- **Seeds:** las 6 `categorias_vehiculo` del schema (Económico, Sedán, SUV, Pickup, Van/Minibus, Lujo).

## 4. Contrato de API

> Prefijo: `/api/v1/vehiculos`. JWT requerido. Paginación estándar.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/vehiculos/categorias` | ver* | — | `List<CategoriaResponse>` | 200 |
| POST | `/api/v1/vehiculos/categorias` | admin, super_admin | `CategoriaRequest` | `CategoriaResponse` | 201/400/409 |
| PUT | `/api/v1/vehiculos/categorias/{id}` | admin, super_admin | `CategoriaRequest` | `CategoriaResponse` | 200/404 |
| GET | `/api/v1/vehiculos` | ver* | `?page&size&estado&categoriaId&q` | `Page<VehiculoResponse>` | 200 |
| GET | `/api/v1/vehiculos/{id}` | ver* | — | `VehiculoDetalleResponse` | 200/404 |
| POST | `/api/v1/vehiculos` | admin, super_admin, agente_vehiculos | `VehiculoRequest` | `VehiculoResponse` | 201/400/409 |
| PUT | `/api/v1/vehiculos/{id}` | admin, super_admin, agente_vehiculos | `VehiculoRequest` | `VehiculoResponse` | 200/400/404 |
| DELETE | `/api/v1/vehiculos/{id}` | admin, super_admin | — (baja) | — | 204/404 |
| PATCH | `/api/v1/vehiculos/{id}/estado` | admin, super_admin, agente_vehiculos | `EstadoRequest{estado}` | `VehiculoResponse` | 200/404 |
| GET | `/api/v1/vehiculos/{id}/imagenes` | ver* | — | `List<ImagenResponse>` | 200 |
| POST | `/api/v1/vehiculos/{id}/imagenes` | admin, super_admin, agente_vehiculos | `ImagenRequest` | `ImagenResponse` | 201 |
| GET | `/api/v1/vehiculos/{id}/mantenimientos` | ver* | — | `List<MantenimientoResponse>` | 200 |
| POST | `/api/v1/vehiculos/{id}/mantenimientos` | admin, super_admin, agente_vehiculos | `MantenimientoRequest` | `MantenimientoResponse` | 201 |
| PATCH | `/api/v1/vehiculos/mantenimientos/{id}/cerrar` | admin, super_admin, agente_vehiculos | `CierreMantenimientoRequest{fechaSalida,costo}` | `MantenimientoResponse` | 200/404 |

> *ver = `admin, super_admin, agente_vehiculos, supervisor` (roles con `vehiculos:ver`).

- **Validaciones:** placa `@NotBlank` (`@Pattern` opcional), marca/modelo `@NotBlank`, anio `@Min/@Max`,
  categoriaId `@NotNull`, precioDia `@NotNull @Positive`. Placa y nroChasis únicos → 409.
- **Errores:** formato `{status,error,timestamp}`.

## 5. Reglas de negocio

1. **Unicidad:** `placa` (obligatoria) y `nro_chasis` (si se informa) únicos → 409.
2. **Baja lógica:** DELETE ⇒ `estado='baja'`, `activo=false` (no borra). No se da de baja si está `en_alquiler`.
3. **Mantenimiento abre estado:** al registrar un mantenimiento **sin fecha de salida**, el vehículo pasa
   a `en_mantenimiento` (si estaba `disponible`). No se permite abrir mantenimiento si está `en_alquiler`.
4. **Cierre de mantenimiento:** al cerrar (`fecha_salida`), si el vehículo estaba `en_mantenimiento`
   vuelve a `disponible`; si se informa `km_entrada`/retorno se puede actualizar `kilometraje_actual`.
5. **Cambio de estado (`PATCH .../estado`):** lo usará M05 para marcar `en_alquiler` al crear un alquiler
   y `disponible` al cerrarlo. Transiciones válidas; no se permite a `baja` desde aquí (eso es DELETE).
6. **Categoría:** `precio_dia` obligatorio y positivo; nombre único. No se puede borrar categoría con
   vehículos asociados (se desactiva).

## 6. Mensajería (RabbitMQ)

No aplica en MVP. (Posible `vehiculo.estado.cambiado` hacia notificaciones/auditoría — post-MVP.)

## 7. Frontend (`features/vehiculos`)

- **Rutas (lazy):** `/vehiculos` (lista), `/vehiculos/:id` (detalle), `/vehiculos/categorias` (gestión), `authGuard`. Enlace en el shell.
- **Componentes:** `VehiculosList` (tabla: placa, marca/modelo, categoría, estado; filtros por estado/categoría
  + búsqueda; "Nuevo" gateado `vehiculos:crear`), `VehiculoForm` (alta/edición con select de categoría),
  `VehiculoDetalle` (datos + imágenes + mantenimientos + acción registrar/cerrar mantenimiento),
  `CategoriasList`/`CategoriaForm` (admin).
- **Estado NgRx `vehiculos`** + servicios HTTP. Permisos con `*appHasPermiso`; errores por snackbar.

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`; `MsAuthClient` `@InjectMock`):**
1. `GET /vehiculos/categorias` → 200 con los 6 seeds.
2. `POST /vehiculos` válido (con categoría seed) → 201; placa duplicada → 409; inválido → 400; sin permiso → 403.
3. `GET /vehiculos` (paginado + filtros estado/categoría/q).
4. `PATCH .../estado` cambia estado → 200; `DELETE` → `baja`; no baja si `en_alquiler`.
5. Mantenimiento: `POST` abre (vehículo → `en_mantenimiento`); `cerrar` → `disponible` + km; `GET` lista.
6. Imágenes: `POST`/`GET`.
- **Unitarios:** transición de estado por mantenimiento; validación de baja en `en_alquiler`.

**Frontend (vitest):** `VehiculosService` (HTTP), `VehiculosList` (MockStore: render + filtro), gating de "Nuevo".

**Smoke E2E (UI → API → DB):** login `admin.demo` → `/vehiculos` → crear vehículo `[DEMO]` con categoría →
aparece en lista → detalle → registrar mantenimiento (estado pasa a `en_mantenimiento`) → cerrarlo
(vuelve a `disponible`); verificar en `db_vehiculos` y que `registrado_por` se resolvió vía ms-auth. 403 por rol.

**Conteo acumulado esperado:** 54 actuales → +~12 backend +~5 front → **suite ≈ 71** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [x] Estructura `com.rental.vehiculos`; entidades + enums (`VARCHAR`/`@Enumerated`); Flyway `V1` (4 tablas, índices, seeds de 6 categorías).
- [x] Repositorios; `VehiculoService` + `CategoriaService` con reglas §5; `MsAuthClient` (token propagado).
- [x] `VehiculoResource` `/api/v1/vehiculos...` con `@RolesAllowed`, OpenAPI, paginación + filtros.
- [x] DTOs validados + responses; `VehiculoMapper`; errores + `PageResponse`.
- [x] `application.properties` (8083, `db_vehiculos`, OIDC, REST client ms-auth), `Dockerfile`, compose + Traefik.
- [x] `mvn test` verde (11/11); levanta en Docker (perfil prod).

### Frontend
- [x] `features/vehiculos` (lista + form + detalle con imágenes/mantenimientos + categorías), rutas lazy + guard, enlace en shell.
- [x] `VehiculosService` + slice NgRx; permisos con `*appHasPermiso`.
- [x] `ng build` + `ng lint` limpios; tests vitest en verde (26/26).

### Integración
- [x] Smoke E2E (crear vehículo → mantenimiento abre/cierra estado), con `registrado_por` vía ms-auth.
- [x] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #5 y `lessons.md` actualizados.

### Verificación realizada (2026-06-17)
- **Backend 11/11** (`mvn test`): categorías seeds, crear 201/409/400/403, 401, cambiar estado,
  mantenimiento abre/cierra estado, baja lógica, imágenes, filtros. `MsAuthClient` mockeado con `@InjectMock`.
- **Frontend 26/26** (vitest): `VehiculosService` (3) + `Vehiculos` componente (2) + acumulados M00–M03.
- **E2E** vía Traefik con JWT de `admin.demo`: 6 categorías; crear vehículo; mantenimiento abre
  (`registrado_por` resuelto vía ms-auth) → `en_mantenimiento`; cerrar → `disponible`; filtro; 401 sin token;
  persiste en `db_vehiculos`. Dato `[DEMO]` limpiado.
- **Suite acumulada = 70** (44 backend: 12+10+11+11 · 26 frontend) — todo verde.
- **Divergencias:** imágenes como metadato `url`; enums VARCHAR; token propagado con
  `@RegisterProvider(AccessTokenRequestReactiveFilter.class)`.
- **Correcciones tras revisión (GATE 2):** (1) el formulario de **edición** ahora carga el detalle
  completo (`GET /{id}`) antes de abrirse — antes se llenaba con el resumen de la lista y mostraba
  vacíos chasis/combustible (mismo fix aplicado a clientes). (2) Se agregó la UI para **cargar
  imágenes** (por URL/metadato) en el detalle del vehículo.

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **Imágenes = metadato `url`** (igual que documentos de M03); upload real a MinIO post-MVP.
- **`registrado_por` vía REST a ms-auth** (mismo patrón que M03; ya establecido).
- **Endpoint `PATCH /estado`** incluido ahora para que M05 lo consuma.
- **Enums VARCHAR + `@Enumerated`**; baja lógica.

**Decisiones resueltas en GATE 1 (2026-06-16):**
1. ✅ **Imágenes = metadato `url`** (upload a MinIO post-MVP).
2. ✅ **Mantenimientos completos** con auto-cambio de estado del vehículo (abrir/cerrar).
3. ✅ **`PATCH /vehiculos/{id}/estado`** incluido ahora (lo consumirá M05).
Además: `registrado_por` vía REST a ms-auth; enums VARCHAR; baja lógica.

**Preguntas abiertas pendientes:** ninguna.
