# Módulo 09 — Notificaciones

> Spec de desarrollo. Se aprueba en **GATE 1** antes de codear.
> Estado actual: 🟠 SPEC EN REVISIÓN · Backend: `ms-notificaciones` (puerto 8088, BD `db_notif`) ·
> Frontend: `features/notificaciones`
>
> Registro y "envío" de avisos a clientes (email/SMS/in-app/WhatsApp) — p. ej. vencimiento de cuota o
> pago registrado. Reutiliza el patrón de los módulos previos (REST clients con token propagado, enums
> VARCHAR, errores, paginación). El envío real (proveedor de email/SMS) es post-MVP: aquí se **simula**.

---

## 1. Objetivo y alcance

**Qué resuelve:** centraliza las notificaciones a clientes: registrarlas, listarlas, "enviarlas"
(simulado) con control de estado e intentos, y reintentar las fallidas. Incluye un generador de
**recordatorios de cuotas** que consulta `ms-arrendamientos`.

**Entra (in scope):**
- `ms-notificaciones` con entidad `Notificacion` + enums `CanalNotif`, `EstadoNotif`.
- API: registrar, listar/detalle (filtros por cliente/canal/estado), **enviar** (simulado), **reintentar**,
  y `recordatorios-cuotas` (genera avisos de cuotas pendientes/vencidas de un arrendamiento).
- **REST clients con token propagado** a `ms-clientes` (cliente válido), `ms-config` (`email_remitente`,
  `nombre_empresa`) y `ms-arrendamientos` (cuotas para recordatorios).
- Frontend `features/notificaciones`: lista (filtros) + registrar + detalle con enviar/reintentar.
- Tests backend (`@QuarkusTest` + `@TestSecurity` + `@InjectMock`) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- Envío real por un proveedor (SMTP/Twilio/WhatsApp API): el envío se **simula** (marca `enviado`); el
  proveedor real es post-MVP.
- Consumo de eventos por RabbitMQ: ningún módulo publica eventos aún (todos lo dejaron post-MVP), así que
  M09 es **API-driven** en el MVP (decisión §10).
- Plantillas avanzadas / editor: `asunto` + `mensaje` libres (con un helper para recordatorios de cuota).

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_notif`, Keycloak, Traefik, shell + `core/auth` |
| Módulo 02 — Auth | Validación de JWT (OIDC). Cliente Keycloak `ms-notificaciones` creado vía **API admin** (ver §10) |
| Módulo 03 — Clientes | **REST Client** a `ms-clientes` (cliente válido) |
| Módulo 07 — Arrendamientos | **REST Client** a `ms-arrendamientos` (cuotas para recordatorios) |
| Módulo 01 — Config | **REST Client** a `ms-config` (`email_remitente`, `nombre_empresa`) |

- **REST Clients que define:** `MsClientesClient`, `MsConfigClient`, `MsArrendamientosClient` (token propagado).
- **Es consumido por (futuro):** ninguno (hoja del grafo). M10 (auditoría) registrará acciones.
- **Eventos:** ninguno en MVP (cuando los módulos publiquen a RabbitMQ, M09 podrá consumirlos — post-MVP).

## 3. Modelo de datos del módulo

**Tabla propia** (BD `db_notif`, Flyway `V1__init_notif.sql`): `notificaciones`.

- **Enums (VARCHAR + `@Enumerated`):** `canal_notif` (`email|sms|in_app|whatsapp`),
  `estado_notif` (`pendiente|enviado|fallido`).
- **`Notificacion`**: clienteId, canal, tipoOrigen (opcional), referenciaId (opcional), asunto, mensaje
  (NOT NULL), estado (def `pendiente`), intentos (def 0), enviadoAt, errorDetalle, createdAt.

## 4. Contrato de API

> Prefijo: `/api/v1/notificaciones`. JWT requerido. Paginación estándar.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/notificaciones` | ver* | `?page&size&estado&clienteId&canal` | `Page<NotificacionResponse>` | 200 |
| GET | `/api/v1/notificaciones/{id}` | ver* | — | `NotificacionResponse` | 200/404 |
| POST | `/api/v1/notificaciones` | gestor** | `NotificacionRequest` | `NotificacionResponse` | 201/400/404 |
| POST | `/api/v1/notificaciones/{id}/enviar` | gestor** | — | `NotificacionResponse` | 200/409 |
| POST | `/api/v1/notificaciones/{id}/reintentar` | gestor** | — | `NotificacionResponse` | 200/409 |
| POST | `/api/v1/notificaciones/recordatorios-cuotas` | gestor** | `RecordatorioRequest{arrendamientoId,canal}` | `List<NotificacionResponse>` | 201/404 |

> *ver = `admin, super_admin, supervisor, agente_cobranzas` · **gestor = `admin, super_admin, agente_cobranzas`.
> Gateo **por roles** (no hay permiso `notificaciones` en el seed — ver §10).

- **Validaciones:** clienteId/canal/mensaje `@NotNull/@NotBlank`.
- **Errores:** formato `{status,error,timestamp}` (GlobalExceptionMapper + BusinessException).

## 5. Reglas de negocio

1. **Cliente válido** (REST a ms-clientes) → 404 si no existe.
2. **Registrar:** estado inicial `pendiente`, `intentos=0`.
3. **Enviar (simulado):** solo desde `pendiente`/`fallido`; incrementa `intentos`, marca `enviado` y
   `enviado_at=ahora` (en MVP el envío siempre "tiene éxito"; el gancho a un proveedor real es post-MVP).
   Reenviar una ya `enviado` → 409.
4. **Reintentar:** alias de enviar para una notificación `fallido` (o `pendiente`).
5. **Recordatorios de cuotas:** consulta las cuotas del arrendamiento (`ms-arrendamientos`); por cada cuota
   `pendiente`/`en_mora` crea una notificación (`tipo_origen=arrendamiento_inmueble`, `referencia_id=cuotaId`,
   mensaje con mes/monto). Devuelve la lista creada.

## 6. Mensajería (RabbitMQ)

No aplica en MVP (API-driven). Cuando los módulos publiquen eventos (`cuota.vencida`, `pago.registrado`),
M09 los consumirá y generará notificaciones automáticamente — post-MVP.

## 7. Frontend (`features/notificaciones`)

- **Rutas (lazy):** `/notificaciones` (lista), `/notificaciones/:id` (detalle), `authGuard` +
  `rolGuard('admin','super_admin','supervisor','agente_cobranzas')`. Enlace en el shell (visible según rol).
- **Componentes:** `Notificaciones` (tabla: cliente, canal, asunto, estado, intentos; filtros por estado/canal;
  "Registrar" visible por rol), `NotificacionForm` (cliente + canal + asunto + mensaje), `NotificacionDetalle`
  (datos + enviar/reintentar).
- **Estado NgRx `notificaciones`** + servicios HTTP. Gateo por **rol** (helper en el componente; no
  `*appHasPermiso` porque no hay permiso dedicado); errores por snackbar.

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`; clients `@InjectMock`):**
1. Registrar válido → 201 `pendiente`; cliente inexistente → 404; inválido → 400; sin rol → 403; sin auth → 401.
2. Enviar → `enviado` (`intentos=1`, `enviado_at`); reenviar → 409.
3. Reintentar una `fallido` → `enviado`.
4. Listar con filtros (estado/canal/cliente).
5. Recordatorios de cuotas (con `ms-arrendamientos` mock devolviendo cuotas) → crea N notificaciones.

**Frontend (vitest):** `NotificacionesService` (HTTP), `Notificaciones` (MockStore: render + filtro).

**Smoke E2E (UI → API → DB):** login `admin.demo` → registrar notificación a un cliente → enviar
(→ `enviado`) → generar recordatorios de cuotas de un arrendamiento → listar; vía Traefik con token real.

**Conteo acumulado esperado:** 140 actuales → +~10 backend +~5 front → **suite ≈ 155** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [ ] Estructura `com.rental.notificaciones`; entidad + enums (VARCHAR); Flyway `V1` (1 tabla, índices).
- [ ] Repositorio; `NotificacionService` (reglas §5, envío simulado, recordatorios); 3 REST clients.
- [ ] `NotificacionResource` `/api/v1/notificaciones...` con `@RolesAllowed`, OpenAPI, paginación + filtros.
- [ ] DTOs validados + responses; `NotificacionMapper`; errores + `PageResponse`.
- [ ] `application.properties` (8088, `db_notif`, OIDC, 3 REST clients), `Dockerfile`, compose + Traefik.
- [ ] Cliente Keycloak `ms-notificaciones` creado vía API admin; `mvn test` verde; levanta en Docker.

### Frontend
- [ ] `features/notificaciones` (lista + registrar + detalle con enviar/reintentar), rutas lazy + rolGuard, enlace en shell.
- [ ] `NotificacionesService` + slice NgRx; gateo por rol.
- [ ] `ng build` + `ng lint` limpios; tests vitest en verde.

### Integración
- [ ] Smoke E2E (registrar → enviar → recordatorios de cuotas) vía Traefik.
- [ ] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #10 y `lessons.md` actualizados.

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **Cliente Keycloak por API admin:** el realm solo tiene clientes hasta M08; re-importar borraría datos
  (`down -v`). Se creará `ms-notificaciones` (confidential, secret `secret`) vía la **API admin de Keycloak**
  en caliente (script en `infrastructure/`), y se añadirá también al `realm-export.json` para futuros arranques.
- **Envío simulado** (sin proveedor real); enums VARCHAR; REST clients con token propagado.

**Preguntas abiertas (para GATE 1):**
- **A)** **Transporte:** ¿**API síncrona con envío simulado** (registrar/enviar/reintentar); **o** integrar
  **RabbitMQ** ahora (requeriría que otros módulos publiquen eventos, que hoy no lo hacen)?
- **B)** **Recordatorios de cuotas:** ¿incluir el endpoint que consulta `ms-arrendamientos` y genera avisos
  (añade REST client a arrendamientos); **o** dejar M09 solo para notificaciones que le envían?
- **C)** **Autorización:** ¿gatear **por roles** (sin permiso nuevo; MVP simple); **o** añadir un permiso
  `notificaciones:*` a `ms-auth` (migración V2 + re-asignar a roles) para gatear con `*appHasPermiso`?
