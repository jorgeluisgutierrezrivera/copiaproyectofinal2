# Módulo 07 — Arrendamientos

> Spec de desarrollo. **Aprobada en GATE 1 (2026-06-17):** cobro de cuota en M07 (marcar pagada), mora
> *lazy* con ms-config, e inspecciones incluidas. El *ledger* de pagos/recibos queda para M08.
> Cerrada en **GATE 2** (2026-06-17).
> Estado actual: ✅ CONCLUIDO (MR !9 → `main` commit `6be354c`, tag `v0.07-modulo-arrendamientos`) ·
> Backend: `ms-arrendamientos` (puerto 8086, BD `db_arrendamientos`) · Frontend: `features/arrendamientos`
>
> Paralelo inmobiliario del Módulo 05 (Alquileres): orquesta el ciclo del arriendo de inmuebles con
> **cuotas mensuales**, contratos e inspecciones, consumiendo `ms-inmuebles`, `ms-clientes`, `ms-auth`
> (y `ms-config` para prefijo de contrato y parámetros de mora). Reutiliza el patrón de M05
> (REST clients con token propagado, enums VARCHAR, errores, paginación).

---

## 1. Objetivo y alcance

**Qué resuelve:** registro y administración de contratos de arrendamiento de inmuebles a mediano/largo
plazo, con generación del **cronograma de cuotas mensuales**, cobro de cuotas, mora, cargos adicionales,
contrato e **inspecciones** de entrada/salida.

**Entra (in scope):**
- `ms-arrendamientos` con entidades `Arrendamiento`, `ContratoArrendamiento`, `CuotaArrendamiento`,
  `CargoAdicionalInmueble`, `InspeccionInmueble` + enums `EstadoArrend`, `EstadoCuota`, `TipoInspeccion`.
- API: crear arrendamiento (snapshot de canon + **generación de cuotas**), finalizar/cancelar, listar/detalle,
  cuotas (listar + **marcar pagada** + recálculo de mora), cargos, contrato, inspecciones.
- **REST clients con token propagado** a `ms-clientes` (cliente válido / lista negra), `ms-inmuebles`
  (inmueble disponible, snapshot `precio_mes`, `PATCH /estado` → `arrendado`/`disponible`), `ms-auth`
  (`usuario_id`/`realizado_por`) y `ms-config` (prefijo de contrato + tasa/gracia de mora).
- Sincronización del estado del inmueble: crear → `arrendado`; finalizar/cancelar → `disponible`.
- Frontend `features/arrendamientos`: lista (filtros) + alta (form con cliente/inmueble/fechas) + detalle
  (cuotas, cargos, contrato, inspecciones, acciones del ciclo); UI gateada con `*appHasPermiso` (`arrend:*`).
- Tests backend (`@QuarkusTest` + `@TestSecurity` + `@InjectMock` de los clients) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- **Registro de pagos genérico / recibos** → Módulo 08 (`ms-pagos`), transversal a ambos dominios. M07
  expone el cobro de la cuota (marcar pagada); el *ledger* de pagos y los recibos los maneja M08.
- PDF real de contrato a MinIO (decisión §10): por ahora metadato (`pdf_url` opcional).
- Renovación/incremento automático anual (campo `incremento_anual` se guarda; la aplicación es post-MVP).
- Notificaciones de vencimiento/mora → Módulo 09.

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_arrendamientos`, Keycloak (cliente `ms-arrendamientos`), Traefik, shell + `core/auth` |
| Módulo 02 — Auth | **REST Client** a `ms-auth` (`usuario_id`/`realizado_por`), token propagado |
| Módulo 03 — Clientes | **REST Client** a `ms-clientes` (cliente válido, no en lista negra) |
| Módulo 06 — Inmuebles | **REST Client** a `ms-inmuebles` (disponibilidad, snapshot `precio_mes`, `PATCH /estado`) |
| Módulo 01 — Config | **REST Client** a `ms-config` (prefijo `prefijo_contrato_i`, `tasa_mora_diaria`, `dias_gracia_mora`) |

- **REST Clients que define:** `MsAuthClient`, `MsClientesClient`, `MsInmueblesClient`, `MsConfigClient`
  (todos con `@RegisterProvider(AccessTokenRequestReactiveFilter.class)`).
- **Es consumido por (futuro):** M08 (pagos) registrará pagos de cuotas; M09 (notificaciones) avisará vencimientos.
- **Eventos:** ninguno en MVP (posible `cuota.vencida` / `arrendamiento.finalizado` → post-MVP).

## 3. Modelo de datos del módulo

**Tablas propias** (BD `db_arrendamientos`, Flyway `V1__init_arrendamientos.sql`):
`arrendamientos`, `contratos_arrendamiento`, `cuotas_arrendamiento`, `cargos_adicionales_inmueble`,
`inspecciones_inmueble`.

- **Enums (VARCHAR + `@Enumerated`):** `estado_arrend` (`activo|finalizado|cancelado|en_mora`),
  `estado_cuota` (`pendiente|pagada|en_mora|condonada`), `tipo_inspeccion` (`entrada|salida|rutina`).
- **`Arrendamiento`**: clienteId, inmuebleId, usuarioId, fechaInicio, fechaFin, canonMensual, depositoPagado,
  diaCobro (1–28), incrementoAnual, estado (def `activo`), motivoFin, observaciones, createdAt, updatedAt.
  Checks `ck_fechas_i` (fin > inicio) y `ck_dia_cobro` (1–28).
- **`ContratoArrendamiento`**: arrendamientoId (único), nroContrato (único), pdfUrl, firmadoCliente,
  firmadoAgente, firmadoAt, createdAt.
- **`CuotaArrendamiento`**: arrendamientoId, mes, anio, fechaVencimiento, monto, montoMora, diasMora,
  estado (def `pendiente`), pagadaAt, createdAt. Único `(arrendamientoId, mes, anio)`.
- **`CargoAdicionalInmueble`**: arrendamientoId, concepto, monto, motivo, registradoPor, createdAt.
- **`InspeccionInmueble`**: arrendamientoId, tipo, fecha, descripcion, condicionGeneral, fotosUrl (texto
  opcional; el array `TEXT[]` se simplifica a un campo de texto en MVP), observaciones, realizadoPor, createdAt.

## 4. Contrato de API

> Prefijo: `/api/v1/arrendamientos`. JWT requerido. Paginación estándar.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/arrendamientos` | ver* | `?page&size&estado&clienteId&inmuebleId` | `Page<ArrendamientoResponse>` | 200 |
| GET | `/api/v1/arrendamientos/{id}` | ver* | — | `ArrendamientoDetalleResponse` | 200/404 |
| POST | `/api/v1/arrendamientos` | gestor** | `ArrendamientoRequest` | `ArrendamientoResponse` | 201/400/409 |
| POST | `/api/v1/arrendamientos/{id}/finalizar` | gestor** | `FinalizarRequest{motivo}` | `ArrendamientoResponse` | 200/409 |
| POST | `/api/v1/arrendamientos/{id}/cancelar` | gestor** | `CancelarRequest{motivo}` | `ArrendamientoResponse` | 200/409 |
| GET | `/api/v1/arrendamientos/{id}/cuotas` | ver* | — | `List<CuotaResponse>` | 200 |
| PATCH | `/api/v1/arrendamientos/cuotas/{id}/pagar` | gestor** | `PagoCuotaRequest{fechaPago?}` | `CuotaResponse` | 200/409 |
| GET | `/api/v1/arrendamientos/{id}/cargos` | ver* | — | `List<CargoResponse>` | 200 |
| POST | `/api/v1/arrendamientos/{id}/cargos` | gestor** | `CargoRequest` | `CargoResponse` | 201 |
| POST | `/api/v1/arrendamientos/{id}/contrato` | gestor** | — | `ContratoResponse` | 201/409 |
| GET | `/api/v1/arrendamientos/{id}/contrato` | ver* | — | `ContratoResponse` | 200/404 |
| GET | `/api/v1/arrendamientos/{id}/inspecciones` | ver* | — | `List<InspeccionResponse>` | 200 |
| POST | `/api/v1/arrendamientos/{id}/inspecciones` | gestor** | `InspeccionRequest` | `InspeccionResponse` | 201 |

> *ver = `admin, super_admin, agente_inmuebles, supervisor` · **gestor = `admin, super_admin, agente_inmuebles`.

- **Validaciones:** clienteId/inmuebleId/fechaInicio/fechaFin `@NotNull`; `fechaFin > fechaInicio`;
  diaCobro 1–28; cargos `concepto @NotBlank`, `monto @Positive`.
- **Errores:** formato `{status,error,timestamp}` (GlobalExceptionMapper + BusinessException).

## 5. Reglas de negocio

1. **Cliente válido y no en lista negra** (409). **Inmueble existe y `disponible`** (409). Vía REST clients.
2. **fecha_fin > fecha_inicio** (400); `dia_cobro` 1–28.
3. **Snapshot de canon** desde `ms-inmuebles` (`precio_mes`); `deposito_pagado` por defecto =
   `deposito_garantia` del inmueble (o el provisto). Se guarda el canon en el arrendamiento (no se re-lee).
4. **Generación de cuotas:** al crear, se generan cuotas mensuales desde `fecha_inicio` hasta `fecha_fin`
   (una por mes), `monto = canon_mensual`, `fecha_vencimiento` = `dia_cobro` de cada mes, estado `pendiente`.
5. **Marcar inmueble `arrendado`** al crear (PATCH a ms-inmuebles); `disponible` al finalizar/cancelar.
6. **Cobro de cuota** (`PATCH /cuotas/{id}/pagar`): estado → `pagada`, `pagada_at`. No re-pagar una cuota ya
   pagada/condonada (409). (El *ledger* de pagos y recibos los registra M08.)
7. **Mora:** al consultar/cobrar, si la cuota está vencida más allá de `dias_gracia_mora`, se calculan
   `dias_mora` y `monto_mora = monto * tasa_mora_diaria% * dias_mora` (parámetros de `ms-config`); la cuota
   pasa a `en_mora`. (Cálculo *lazy*; el recálculo programado es post-MVP.)
8. **Transiciones:** `activo → finalizado | cancelado`; no se finaliza/cancela uno ya cerrado (409).
9. **Contrato:** `nro_contrato = <prefijo_contrato_i de ms-config>-<secuencial>` (`ARR-00001`); único, duplicado 409.
10. **Inspecciones:** `entrada` (al inicio), `salida` (al final), `rutina`; `realizado_por` vía ms-auth.

## 6. Mensajería (RabbitMQ)

No aplica en MVP. (Posible `cuota.vencida`/`arrendamiento.finalizado` hacia notificaciones/pagos — post-MVP.)

## 7. Frontend (`features/arrendamientos`)

- **Rutas (lazy):** `/arrendamientos` (lista), `/arrendamientos/:id` (detalle), `authGuard`. Enlace en el shell.
- **Componentes:** `Arrendamientos` (tabla: cliente, inmueble, período, canon, estado; filtro por estado;
  "Nuevo" gateado `arrend:crear`), `ArrendamientoForm` (cliente + inmueble disponible + fechas + díaCobro +
  depósito), `ArrendamientoDetalle` (datos + cuotas con pagar, cargos, contrato, inspecciones, finalizar/cancelar)
  + diálogos (cargo, inspección).
- **Estado NgRx `arrendamientos`** + servicios HTTP. Para elegir cliente/inmueble en el alta se consultan
  `ms-clientes` y `ms-inmuebles` (estado `disponible`). Permisos con `*appHasPermiso`; errores por snackbar.

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`; clients `@InjectMock`):**
1. Crear arrendamiento válido → 201, estado `activo`, cuotas generadas (n meses); inmueble → `arrendado`.
2. Cliente en lista negra → 409; inmueble no disponible → 409; sin permiso → 403; sin auth → 401.
3. Listar cuotas; **pagar** una cuota → `pagada`; re-pagar → 409.
4. Cargo: agregar + listar. Contrato: generar (`ARR-…`) + duplicado 409.
5. Inspección: registrar (`entrada`) + listar. Finalizar → `finalizado` + inmueble `disponible`.
6. Cálculo de mora (cuota vencida con config mock) → `en_mora` + `monto_mora` > 0.

**Frontend (vitest):** `ArrendamientosService` (HTTP), `Arrendamientos` (MockStore: render + filtro), gating de "Nuevo".

**Smoke E2E (UI → API → DB):** login `admin.demo` → crear arrendamiento (cliente + inmueble disponible) →
cuotas generadas, inmueble `arrendado` → pagar 1ª cuota → agregar cargo → generar contrato (`ARR-00001`) →
registrar inspección de entrada → finalizar (inmueble vuelve a `disponible`); verificado vía Traefik con token real.

**Conteo acumulado esperado:** 106 actuales (67 backend + 39 front) → +~13 backend +~5 front → **suite ≈ 124** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [x] Estructura `com.rental.arrendamientos`; entidades + enums (VARCHAR); Flyway `V1` (5 tablas, checks, índices).
- [x] Repositorios; `ArrendamientoService` (reglas §5, generación de cuotas, mora); 4 REST clients (token propagado).
- [x] `ArrendamientoResource` `/api/v1/arrendamientos...` con `@RolesAllowed`, OpenAPI, paginación + filtros.
- [x] DTOs validados + responses; `ArrendamientoMapper`; errores + `PageResponse`.
- [x] `application.properties` (8086, `db_arrendamientos`, OIDC, 4 REST clients), `Dockerfile`, compose + Traefik.
- [x] `mvn test` verde (12/12); levanta en Docker (perfil prod, Flyway V1 OK).

### Frontend
- [x] `features/arrendamientos` (lista + alta + detalle con cuotas/cargos/contrato/inspecciones), rutas lazy + guard, enlace en shell.
- [x] `ArrendamientosService` + slice NgRx; permisos con `*appHasPermiso` (`arrend:*`).
- [x] `ng build` + `ng lint` limpios; tests vitest en verde (46/46 suite completa).

### Integración
- [x] Smoke E2E (crear → cuotas → pagar → contrato → inspección → finalizar) con sincronización del inmueble.
- [x] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #8 y `lessons.md` actualizados.

### Verificación (2026-06-17)
- **Backend** `ms-arrendamientos`: `mvn test` → **12/12** (crear+cuotas, lista negra/no disponible 409, 403/401,
  pagar cuota + duplicado 409, mora con config mock, cargos, contrato `ARR-` + duplicado, inspección, finalizar).
- **Frontend**: `ng lint` limpio · vitest **46/46** (incl. servicio 5 + lista 2 del módulo).
- **E2E** `infrastructure/smoke-arrendamientos.ps1` (Traefik :80, token real): **10/10** — crear (canon snapshot),
  inmueble→`arrendado`, 5 cuotas generadas, pagar 1ª cuota, cargo, contrato `ARR-00001` + duplicado 409,
  inspección de entrada, finalizar→`finalizado` con inmueble de vuelta a `disponible`.

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **Generación de cuotas al crear** (una por mes entre inicio y fin); snapshot de canon desde ms-inmuebles.
- **Sincronización del estado del inmueble** vía `PATCH /inmuebles/{id}/estado` (creado en M06).
- **Contratos** con prefijo `prefijo_contrato_i` de ms-config; PDF post-MVP.
- **REST clients con token propagado** (patrón M05); enums VARCHAR; `fotos_url` de inspección simplificado a texto.

**Decisiones resueltas en GATE 1 (2026-06-17):**
1. ✅ **Cobro de cuotas en M07 ahora:** `PATCH /cuotas/{id}/pagar` marca la cuota `pagada`; el *ledger* de
   pagos y recibos lo registra M08.
2. ✅ **Mora *lazy* con `ms-config`:** al consultar/cobrar se calcula `dias_mora`/`monto_mora`
   (`tasa_mora_diaria`, `dias_gracia_mora`) y la cuota pasa a `en_mora`; la mora programada es post-MVP.
3. ✅ **Inspecciones incluidas** (entrada/salida/rutina) con `realizado_por` vía ms-auth; `fotos_url` a texto.

**Preguntas abiertas pendientes:** ninguna.
