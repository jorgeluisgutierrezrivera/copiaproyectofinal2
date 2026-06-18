# Módulo 08 — Pagos

> Spec de desarrollo. **Aprobada en GATE 1 (2026-06-17):** un pago de cuota marca la cuota pagada en M07
> (*best-effort*), estado `procesado` inmediato (caja), y recibos numerados incluidos.
> Cerrada en **GATE 2** (2026-06-17).
> Estado actual: ✅ CONCLUIDO (MR !10 → `main` commit `da628b5`, tag `v0.08-modulo-pagos`) ·
> Backend: `ms-pagos` (puerto 8087, BD `db_pagos`) · Frontend: `features/pagos`
>
> Módulo de pagos **genérico y transversal** a ambos dominios: registra pagos y emite recibos para
> alquileres de vehículo (M05) y arrendamientos de inmueble (M07). Reutiliza el patrón de M05/M07
> (REST clients con token propagado, enums VARCHAR, errores, paginación). Cierra el pendiente que M07
> dejó anotado: el *ledger* de pagos y la marca de cuota pagada.

---

## 1. Objetivo y alcance

**Qué resuelve:** registro centralizado de pagos (anticipos, saldos, depósitos, **cuotas**, cargos extra,
devoluciones) con **método de pago**, estado, y **recibos** numerados; transversal a alquileres y
arrendamientos. Cuando el pago salda una **cuota de arrendamiento**, marca esa cuota como pagada en M07.

**Entra (in scope):**
- `ms-pagos` con entidades `Pago`, `Recibo` + enums `TipoOrigenPago`, `TipoPago`, `MetodoPago`, `EstadoPago`.
- API: registrar pago, listar/detalle (filtros por cliente/origen/referencia/estado), anular, **emitir recibo**.
- **REST clients con token propagado** a `ms-clientes` (cliente válido), `ms-auth` (`registrado_por`/
  `emitido_por`), `ms-config` (`prefijo_recibo`, `moneda`) y `ms-arrendamientos` (marcar cuota pagada).
- Integración: al registrar un pago `tipo_pago=cuota` de `arrendamiento_inmueble`, marca la cuota
  (`referencia_id`) como pagada en M07 (*best-effort*).
- Frontend `features/pagos`: lista (filtros) + registrar pago + detalle con emisión de recibo; UI gateada con `*appHasPermiso` (`pagos:*`).
- Tests backend (`@QuarkusTest` + `@TestSecurity` + `@InjectMock`) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- Pasarela de pago real (Stripe/QR bancario): `metodo_pago` y `referencia_externa` se registran, sin integración externa.
- PDF real del recibo a MinIO (decisión §10): por ahora metadato (`pdf_url` opcional) + número de recibo.
- Mora programada / cálculo masivo: la mora *lazy* vive en M07; aquí solo se cobra el monto indicado.
- Conciliación contable / reportes financieros → Módulo 11 (dashboard).

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_pagos`, Keycloak (cliente `ms-pagos`), Traefik, shell + `core/auth` |
| Módulo 02 — Auth | **REST Client** a `ms-auth` (`registrado_por`/`emitido_por`), token propagado |
| Módulo 03 — Clientes | **REST Client** a `ms-clientes` (cliente válido) |
| Módulo 07 — Arrendamientos | **REST Client** a `ms-arrendamientos` (marcar cuota pagada) |
| Módulo 01 — Config | **REST Client** a `ms-config` (`prefijo_recibo`, `moneda`) |

- **REST Clients que define:** `MsAuthClient`, `MsClientesClient`, `MsConfigClient`, `MsArrendamientosClient`
  (todos con `@RegisterProvider(AccessTokenRequestReactiveFilter.class)`).
- **Es consumido por (futuro):** M09 (notificaciones) podrá avisar de pagos/recibos; M11 (dashboard) lee totales.
- **Eventos:** ninguno en MVP (posible `pago.registrado` → notificaciones/auditoría post-MVP).

## 3. Modelo de datos del módulo

**Tablas propias** (BD `db_pagos`, Flyway `V1__init_pagos.sql`): `pagos`, `recibos`.

- **Enums (VARCHAR + `@Enumerated`):** `tipo_origen_pago` (`alquiler_vehiculo|arrendamiento_inmueble`),
  `tipo_pago` (`anticipo|saldo|deposito|cuota|cargo_extra|devolucion`),
  `metodo_pago` (`efectivo|transferencia|tarjeta|qr|otro`),
  `estado_pago` (`pendiente|procesado|fallido|reembolsado`).
- **`Pago`**: clienteId, tipoOrigen, referenciaId (alquiler/arrendamiento/cuota según origen), tipoPago,
  metodoPago, monto (>0), estado (def `procesado`), referenciaExterna, notas, registradoPor, pagadoAt, createdAt.
- **`Recibo`**: pagoId (único), nroRecibo (único), pdfUrl, emitidoPor, emitidoAt.
- **Seeds:** ninguno (config `prefijo_recibo='REC'` ya existe en M01).

## 4. Contrato de API

> Prefijo: `/api/v1/pagos`. JWT requerido. Paginación estándar.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/pagos` | ver* | `?page&size&estado&clienteId&tipoOrigen&referenciaId` | `Page<PagoResponse>` | 200 |
| GET | `/api/v1/pagos/{id}` | ver* | — | `PagoDetalleResponse` | 200/404 |
| POST | `/api/v1/pagos` | gestor** | `PagoRequest` | `PagoResponse` | 201/400/404/409 |
| POST | `/api/v1/pagos/{id}/anular` | gestor** | `AnularRequest{motivo}` | `PagoResponse` | 200/409 |
| POST | `/api/v1/pagos/{id}/recibo` | gestor** | — | `ReciboResponse` | 201/409 |
| GET | `/api/v1/pagos/{id}/recibo` | ver* | — | `ReciboResponse` | 200/404 |

> *ver = `admin, super_admin, agente_cobranzas, supervisor` · **gestor = `admin, super_admin, agente_cobranzas`.

- **Validaciones:** clienteId/tipoOrigen/referenciaId/tipoPago/metodoPago `@NotNull`; `monto @Positive`.
- **Errores:** formato `{status,error,timestamp}` (GlobalExceptionMapper + BusinessException).

## 5. Reglas de negocio

1. **Cliente válido** (vía REST a ms-clientes) → si no existe, 404.
2. **Monto positivo** (`> 0`) → 400/409. `referencia_externa` y `notas` opcionales.
3. **Registro de pago:** estado inicial `procesado`, `pagado_at = ahora` (caja); `registrado_por` vía ms-auth.
4. **Integración con cuotas:** si `tipo_origen=arrendamiento_inmueble` y `tipo_pago=cuota`, tras registrar el
   pago se marca la cuota `referencia_id` como pagada en `ms-arrendamientos` (*best-effort*: si ya estaba
   pagada o falla, se registra el pago igualmente y se loguea).
5. **Anular pago:** `procesado → reembolsado` con motivo; no se anula uno ya `reembolsado`/`fallido` (409).
   No se anula un pago con recibo emitido (se debe revertir el recibo primero) → 409.
6. **Recibo:** solo para pago `procesado`; `nro_recibo = <prefijo_recibo de ms-config>-<secuencial>`
   (`REC-00001`); único por pago (duplicado → 409); `emitido_por` vía ms-auth.

## 6. Mensajería (RabbitMQ)

No aplica en MVP. (Posible `pago.registrado`/`recibo.emitido` hacia notificaciones/auditoría — post-MVP.)

## 7. Frontend (`features/pagos`)

- **Rutas (lazy):** `/pagos` (lista), `/pagos/:id` (detalle), `authGuard`. Enlace en el shell.
- **Componentes:** `Pagos` (tabla: cliente, origen, tipo, método, monto, estado; filtros por estado/origen;
  "Registrar" gateado `pagos:crear`), `PagoForm` (cliente + tipoOrigen + tipoPago + métodoPago + monto +
  referenciaId + referenciaExterna/notas), `PagoDetalle` (datos + anular + emitir/ver recibo).
- **Estado NgRx `pagos`** + servicios HTTP. Permisos con `*appHasPermiso`; errores por snackbar.

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`; clients `@InjectMock`):**
1. Registrar pago válido → 201, estado `procesado`; cliente inexistente → 404; inválido → 400; sin permiso → 403; sin auth → 401.
2. Pago `tipo_pago=cuota` de arrendamiento → invoca `ms-arrendamientos` (verificado con mock).
3. Listar con filtros (estado/origen/cliente/referencia).
4. Anular pago `procesado` → `reembolsado`; anular de nuevo → 409.
5. Emitir recibo (`REC-…`) + duplicado 409; recibo sobre pago no procesado → 409.

**Frontend (vitest):** `PagosService` (HTTP), `Pagos` (MockStore: render + filtro), gating de "Registrar".

**Smoke E2E (UI → API → DB):** login `admin.demo` → registrar pago de **cuota** de un arrendamiento
existente → la cuota queda `pagada` en M07 → emitir recibo (`REC-00001`) → anular un segundo pago →
verificado vía Traefik con token real.

**Conteo acumulado esperado:** 124 actuales (67 backend + 46 + ... ) → +~11 backend +~5 front → **suite ≈ 140** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [x] Estructura `com.rental.pagos`; entidades + enums (VARCHAR); Flyway `V1` (2 tablas, índices, check monto).
- [x] Repositorios; `PagoService` (reglas §5, integración cuota); 4 REST clients (token propagado).
- [x] `PagoResource` `/api/v1/pagos...` con `@RolesAllowed`, OpenAPI, paginación + filtros.
- [x] DTOs validados + responses; `PagoMapper`; errores + `PageResponse`.
- [x] `application.properties` (8087, `db_pagos`, OIDC, 4 REST clients), `Dockerfile`, compose + Traefik.
- [x] `mvn test` verde (11/11); levanta en Docker (perfil prod, Flyway V1 OK).

### Frontend
- [x] `features/pagos` (lista + registrar + detalle con anular/recibo), rutas lazy + guard, enlace en shell.
- [x] `PagosService` + slice NgRx; permisos con `*appHasPermiso` (`pagos:*`).
- [x] `ng build` + `ng lint` limpios; tests vitest en verde (52/52 suite completa).

### Integración
- [x] Smoke E2E (registrar pago de cuota → cuota pagada en M07 → recibo → anular) vía Traefik.
- [x] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #9 y `lessons.md` actualizados.

### Verificación (2026-06-17)
- **Backend** `ms-pagos`: `mvn test` → **11/11** (registrar 201/400/403/404/401, marca cuota en M07 verificada
  con mock, listar, anular + duplicado 409, recibo `REC-` + duplicado, anular con recibo 409, recibo de no procesado 409).
- **Frontend**: `ng lint` limpio · vitest **52/52** (incl. servicio 4 + lista 2 del módulo).
- **E2E** `infrastructure/smoke-pagos.ps1` (Traefik :80, token real): **7/7** — registrar pago de cuota
  (procesado) → **cuota marcada `pagada` en M07** → recibo `REC-00001` + duplicado 409 → anular 2º pago
  (`reembolsado`) → listar pagos del cliente.

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **Pago genérico** con `tipo_origen` + `referencia_id` (alquiler/arrendamiento/cuota); transversal a ambos dominios.
- **Recibos** con prefijo `prefijo_recibo` de ms-config; PDF post-MVP.
- **REST clients con token propagado** (patrón M05/M07); enums VARCHAR.

**Decisiones resueltas en GATE 1 (2026-06-17):**
1. ✅ **Integración con cuotas:** al registrar un pago `tipo_pago=cuota` de `arrendamiento_inmueble`, se marca
   la cuota (`referencia_id`) pagada en `ms-arrendamientos` (*best-effort*: si ya estaba pagada o falla, el
   pago se registra igual y se loguea).
2. ✅ **Estado `procesado` inmediato** al registrar (caja), `pagado_at = ahora`; anular → `reembolsado`.
3. ✅ **Recibos numerados** (`REC-#####`, prefijo de ms-config) incluidos; PDF a MinIO post-MVP.

**Preguntas abiertas pendientes:** ninguna.
