# Módulo 05 — Alquileres de vehículo

> Spec de desarrollo. Aprobada en **GATE 1** y cerrada en **GATE 2** (2026-06-17).
> Estado actual: ✅ CONCLUIDO (MR !7 → `main` commit `9c7767d`, tag `v0.05-modulo-alquileres-v`) ·
> Backend: `ms-alquileres-v` (puerto 8084, BD `db_alquileres_v`) · Frontend: `features/alquileres`
>
> Primer módulo **transaccional** y de mayor integración: orquesta el ciclo de vida del alquiler
> consumiendo `ms-clientes`, `ms-vehiculos`, `ms-auth` (y `ms-config` para el nro de contrato).

---

## 1. Objetivo y alcance

**Qué resuelve:** el ciclo de vida del alquiler de un vehículo: **reservar → entregar → completar/
cancelar**, con sus cargos adicionales y contrato, manteniendo sincronizado el estado del vehículo.

**Entra (in scope):**
- `ms-alquileres-v` con entidades `AlquilerVehiculo`, `ContratoVehiculo`, `CargoAdicionalVehiculo`
  + enum `EstadoAlquilerV`.
- API `/api/v1/alquileres-vehiculo` (crear reserva, listar/detalle, entregar, completar, cancelar) +
  subrecursos cargos y contrato.
- **Validaciones inter-servicio:** cliente existe y NO está en lista negra (`ms-clientes`); vehículo
  existe y está `disponible` (`ms-vehiculos`); un vehículo no puede tener dos alquileres
  reservado/activo solapados (BD propia).
- **Sincronización de estado del vehículo:** al reservar ⇒ `en_alquiler` (PATCH a `ms-vehiculos`);
  al completar/cancelar ⇒ `disponible`.
- **Cálculo de totales y cargos** (km excedente / combustible) según decisión §10.
- **Contrato** con `nro_contrato` (prefijo desde `ms-config`) — PDF post-MVP (decisión §10).
- Frontend `features/alquileres`: lista (filtros por estado), wizard/form de reserva, detalle con
  acciones (entregar, completar, cancelar), cargos y contrato; UI gateada con `*appHasPermiso`.

**NO entra (out of scope):**
- Cobros/pagos del alquiler → Módulo 08 (`ms-pagos`) referenciará `alquileres_vehiculo.id`.
- Generación de PDF del contrato (post-MVP); aquí solo el `nro_contrato` y metadatos.
- Mora automática programada (job) — el estado `en_mora` se puede fijar manualmente; el cálculo
  automático periódico es post-MVP.

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_alquileres_v`, Keycloak, Traefik, shell + `core/auth` |
| Módulo 02 — Auth | `ms-auth` → `usuario_id` del agente (REST, token propagado) |
| Módulo 03 — Clientes | `ms-clientes` → validar cliente + lista negra (REST) |
| Módulo 04 — Vehículos | `ms-vehiculos` → validar disponibilidad, tarifa de categoría, **PATCH estado** (REST) |
| Módulo 01 — Config | `ms-config` → `prefijo_contrato_v` (si se incluyen contratos) |

- **REST Clients que define:** `MsAuthClient`, `MsClientesClient`, `MsVehiculosClient`, `MsConfigClient`
  (todos con propagación de token vía `AccessTokenRequestReactiveFilter`).
- **Es consumido por (futuro):** M08 (pagos) referencia `alquileres_vehiculo.id` (`tipo_origen=alquiler_vehiculo`).
- **Eventos (post-MVP):** `alquiler_vehiculo.creado/completado/en_mora` hacia notificaciones/auditoría.

## 3. Modelo de datos del módulo

**Tablas propias** (BD `db_alquileres_v`, Flyway `V1__init_alquileres.sql`):
`alquileres_vehiculo`, `contratos_vehiculo`, `cargos_adicionales_vehiculo`.

- **Enum (VARCHAR + `@Enumerated`):** `estado_alquiler_v` (`reservado|activo|completado|cancelado|en_mora`).
- **`AlquilerVehiculo`**: clienteId, vehiculoId, usuarioId (refs lógicas a otras BD, sin FK física),
  fechaInicio, fechaFinPrevista, fechaFinReal, precioDia, depositoCobrado, totalEstimado, totalFinal,
  kmSalida, kmRetorno, combustibleSalida, combustibleRetorno, estado (def reservado), lugarEntrega,
  lugarDevolucion, observaciones, createdAt, updatedAt. Constraints `ck_fechas_v`, `ck_km`.
- **`ContratoVehiculo`**: alquilerId (único), nroContrato (único), pdfUrl, firmadoCliente, firmadoAgente, firmadoAt, createdAt.
- **`CargoAdicionalVehiculo`**: alquilerId, concepto, monto, motivo, registradoPor, createdAt.

## 4. Contrato de API

> Prefijo: `/api/v1/alquileres-vehiculo`. JWT requerido. Paginación estándar.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/` | ver* | `?page&size&estado&clienteId&vehiculoId` | `Page<AlquilerResponse>` | 200 |
| GET | `/{id}` | ver* | — | `AlquilerDetalleResponse` | 200/404 |
| POST | `/` | gestores | `ReservaRequest` | `AlquilerResponse` | 201/400/404/409 |
| POST | `/{id}/entregar` | gestores | `EntregaRequest{kmSalida,combustibleSalida,lugarEntrega}` | `AlquilerResponse` | 200/409 |
| POST | `/{id}/completar` | gestores | `DevolucionRequest{kmRetorno,combustibleRetorno,fechaFinReal,lugarDevolucion}` | `AlquilerDetalleResponse` | 200/409 |
| POST | `/{id}/cancelar` | gestores | `{motivo}` | `AlquilerResponse` | 200/409 |
| GET | `/{id}/cargos` | ver* | — | `List<CargoResponse>` | 200 |
| POST | `/{id}/cargos` | gestores | `CargoRequest{concepto,monto,motivo}` | `CargoResponse` | 201 |
| POST | `/{id}/contrato` | gestores | — | `ContratoResponse` | 201/409 |
| GET | `/{id}/contrato` | ver* | — | `ContratoResponse` | 200/404 |

> *ver = `admin, super_admin, agente_vehiculos, supervisor`; gestores = `admin, super_admin, agente_vehiculos`.

- **`ReservaRequest`:** clienteId, vehiculoId (`@NotNull`), fechaInicio, fechaFinPrevista (`@NotNull`,
  fin ≥ inicio), depositoCobrado?, lugarEntrega?, observaciones?. `precio_dia` y `deposito` se toman de
  la **categoría** del vehículo (snapshot), no del request.
- **Errores:** `{status,error,timestamp}` (404 cliente/vehículo; 409 lista negra / vehículo no disponible / solape / transición inválida).

## 5. Reglas de negocio

1. **Crear reserva:** cliente debe existir y `lista_negra=false` (→ `ms-clientes`, si no → 409);
   vehículo debe existir y estar `disponible` (→ `ms-vehiculos`, si no → 409); no debe haber otro
   alquiler `reservado`/`activo` del mismo vehículo solapado en fechas (BD propia → 409). Se **snapshotea**
   `precio_dia` y `deposito` de la categoría. `total_estimado = precio_dia * días`. Estado = `reservado`.
   Tras crear, el vehículo pasa a `en_alquiler` (PATCH `ms-vehiculos`). `usuario_id` vía `ms-auth`.
2. **Entregar:** `reservado → activo`; registra `km_salida`, `combustible_salida`, `lugar_entrega`.
3. **Completar (devolución):** `activo → completado`; registra `km_retorno` (≥ km_salida),
   `combustible_retorno`, `fecha_fin_real`. Cálculo de cargos automáticos (decisión §10):
   - **km excedente:** si `km_retorno - km_salida > km_libre_dia * días` ⇒ cargo `(exceso) * costo_km_extra`.
   - **combustible:** si `combustible_retorno < combustible_salida` ⇒ cargo por diferencia (tarifa fija configurable).
   `total_final = total_estimado + Σ cargos`. El vehículo vuelve a `disponible` (PATCH `ms-vehiculos`).
4. **Cancelar:** desde `reservado`/`activo` → `cancelado` (motivo); el vehículo vuelve a `disponible`.
5. **Transiciones válidas** únicamente las anteriores; cualquier otra → 409.
6. **Cargos manuales:** se pueden añadir cargos adicionales en cualquier momento previo a `completado`.
7. **Contrato:** `nro_contrato = <prefijo_contrato_v de ms-config>-<secuencial>`; único; un alquiler tiene
   a lo sumo un contrato (409 si ya existe).

## 6. Mensajería (RabbitMQ)

No aplica en MVP (eventos `alquiler_vehiculo.*` hacia notificaciones/auditoría — Módulos 09/10).

## 7. Frontend (`features/alquileres`)

- **Rutas (lazy):** `/alquileres` (lista + filtros), `/alquileres/nuevo` (reserva), `/alquileres/:id`
  (detalle), `authGuard`. Enlace en el shell.
- **Componentes:** `AlquileresList` (tabla: cliente, vehículo, fechas, estado; filtro por estado),
  `ReservaForm` (selección de cliente y vehículo disponible, fechas, depósito),
  `AlquilerDetalle` (datos + acciones entregar/completar/cancelar + cargos + contrato).
- **Estado NgRx `alquileres`** + servicios HTTP. Para elegir cliente/vehículo en la reserva se consultan
  los servicios de clientes/vehículos (vía sus APIs por Traefik). Permisos con `*appHasPermiso`.

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`; REST clients mockeados con `@InjectMock`):**
1. Crear reserva OK (mocks: cliente activo, vehículo disponible) → 201, estado `reservado`, total calculado, PATCH vehículo invocado.
2. Reserva con cliente en lista negra → 409; con vehículo no disponible → 409; solape de fechas → 409; cliente/vehículo inexistente → 404.
3. Entregar `reservado→activo`; transición inválida (entregar un completado) → 409.
4. Completar `activo→completado`: calcula cargos por km excedente; `total_final`; vehículo → disponible.
5. Cancelar → `cancelado` + vehículo disponible.
6. Cargos: `POST`/`GET`. Contrato: `POST` genera nro (mock ms-config) ; segundo `POST` → 409.
7. Permisos: rol sin permiso → 403; sin token → 401.
- **Unitarios:** cálculo de días/total; cálculo de cargo por km; validación de transiciones; solape de fechas.

**Frontend (vitest):** `AlquileresService` (HTTP), `AlquileresList` (MockStore: render + filtro), gating.

**Smoke E2E (UI → API → DB):** login `admin.demo` → crear cliente y vehículo (de M03/M04) → crear
reserva `[DEMO]` (el vehículo pasa a `en_alquiler`) → entregar → completar (vehículo vuelve a
`disponible`, total/cargos calculados) → verificar en `db_alquileres_v` y el estado del vehículo en
`db_vehiculos`. Probar lista negra (409) y 403.

**Conteo acumulado esperado:** 70 actuales → +~14 backend +~5 front → **suite ≈ 89** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [x] Estructura `com.rental.alquileres`; entidades + enum; Flyway `V1` (3 tablas, constraints, índices).
- [x] Repositorios (incl. solape de fechas); `AlquilerService` con reglas §5; REST clients (auth/clientes/vehiculos/config).
- [x] Resource `/api/v1/alquileres-vehiculo...` con `@RolesAllowed`, OpenAPI, paginación + filtros.
- [x] DTOs validados + responses; mappers; errores + `PageResponse`.
- [x] `application.properties` (8084, `db_alquileres_v`, OIDC, REST clients), `Dockerfile`, compose + Traefik.
- [x] `mvn test` verde (11/11); levanta en Docker (prod, Flyway V1 OK).

### Frontend
- [x] `features/alquileres` (lista + reserva + detalle con acciones, cargos, contrato), rutas lazy + guard, enlace en shell.
- [x] Servicios HTTP + slice NgRx; permisos con `*appHasPermiso` (`alquileres_v:*`).
- [x] `ng build` + `ng lint` limpios; tests vitest en verde (33/33 suite completa).

### Integración
- [x] Smoke E2E (reservar → entregar → completar) con sincronización del estado del vehículo y validaciones.
- [x] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #6 y `lessons.md` actualizados.

### Verificación (2026-06-17)
- **Backend** `ms-alquileres-v`: `mvn test` → **11/11**. **ms-vehiculos** (con `PATCH /kilometraje`): **11/11**.
- **Frontend**: `ng lint` limpio · vitest **33/33** (incl. servicio 5 + lista 2 del módulo).
- **E2E** `infrastructure/smoke-alquileres-v.ps1` (Traefik :80, token real): **9/9** — reservar (total estimado 175),
  vehículo→`en_alquiler`, entregar→`activo`, completar→`completado` (total final 1250 con cargos automáticos
  *Km excedente* + *Combustible faltante*), vehículo→`disponible` con km sincronizado (8000), contrato `ALQ-00001`
  y duplicado→409.

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **Snapshot de tarifa** desde la categoría del vehículo (`precio_dia`, `deposito`, `km_libre_dia`,
  `costo_km_extra`) al crear la reserva, vía `ms-vehiculos`.
- **Sincronización de estado del vehículo** vía `PATCH /vehiculos/{id}/estado` (creado en M04).
- **REST clients con token propagado** (patrón M03/M04).

**Decisiones resueltas en GATE 1 (2026-06-17):**
1. ✅ **Cargos automáticos** en la devolución: km excedente (`(kmRecorrido - km_libre_dia*días) *
   costo_km_extra`) y combustible faltante (diferencia * tarifa fija), además de cargos manuales.
   `total_final = total_estimado + Σ cargos`.
2. ✅ **Contratos** con `nro_contrato = <prefijo_contrato_v de ms-config>-<secuencial>`; PDF post-MVP.
3. ✅ **`PATCH /vehiculos/{id}/kilometraje`** nuevo en ms-vehiculos; al completar se sincroniza
   `kilometraje_actual = km_retorno` (pequeño añadido al M04, en esta rama).
Además: snapshot de tarifa desde categoría; sync de estado vía `PATCH /estado`; REST clients con token propagado.

**Preguntas abiertas pendientes:** ninguna.
