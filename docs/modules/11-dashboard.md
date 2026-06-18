# Módulo 11 — Dashboard

> Spec de desarrollo. **Aprobada en GATE 1 (2026-06-18):** agregador stateless (sin BD), tarjetas KPI +
> barras CSS (sin librería de gráficos), y nueva pestaña `/dashboard`. Cerrada en **GATE 2** (2026-06-18).
> Estado actual: ✅ CONCLUIDO (MR !13 → `main` commit `e31b6ad`, tag `v0.11-modulo-dashboard`) ·
> Backend: `ms-dashboard` (puerto 8091, **sin BD propia**) · Frontend: `features/dashboard`
>
> Módulo **final**: panel de indicadores que **agrega** datos de los demás microservicios (vehículos,
> inmuebles, alquileres, arrendamientos, clientes, pagos) vía REST con token propagado. Es el único
> servicio **sin base de datos** (stateless). Gateado por el permiso `reportes:ver` (ya en el seed).

---

## 1. Objetivo y alcance

**Qué resuelve:** una vista ejecutiva con los KPIs del negocio (flota disponible, inmuebles arrendados,
alquileres/arrendamientos activos, clientes, pagos procesados) consolidando en tiempo real lo que exponen
los demás microservicios.

**Entra (in scope):**
- `ms-dashboard` **stateless** (sin BD, sin Flyway): solo REST clients + un endpoint de resumen.
- API: `GET /api/v1/dashboard/resumen` → KPIs agregados (conteos por estado de cada dominio).
- **REST clients con token propagado** a `ms-vehiculos`, `ms-inmuebles`, `ms-alquileres-v`,
  `ms-arrendamientos`, `ms-clientes`, `ms-pagos` (leyendo `totalElements` de sus listados con `size=1`).
- Agregación **best-effort**: si un servicio no responde, su KPI cae a 0 sin romper el resto.
- Frontend `features/dashboard`: tarjetas de KPI (y barras simples CSS), gateado con `*appHasPermiso('reportes:ver')`.
- Tests backend (`@QuarkusTest` + `@TestSecurity` + `@InjectMock`) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- Series temporales / históricos / gráficos avanzados (librería de charts): post-MVP (se usan barras CSS).
- Almacenamiento o caché propio: el dashboard no persiste nada (se consulta en vivo).
- Exportación a PDF/Excel: post-MVP.

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | Keycloak (cliente `ms-dashboard` vía API admin), Traefik, shell + `core/auth` |
| Módulo 02 — Auth | Validación de JWT; permiso `reportes:ver` (ya seedeado para admin/super_admin/supervisor) |
| M03/M04/M05/M06/M07/M08 | **REST clients** (token propagado) a clientes/vehículos/alquileres/inmuebles/arrendamientos/pagos |

- **REST Clients que define:** `MsVehiculosClient`, `MsInmueblesClient`, `MsAlquileresClient`,
  `MsArrendamientosClient`, `MsClientesClient`, `MsPagosClient` (todos token propagado).
- **Es consumido por:** nadie (hoja). Es la capa de presentación ejecutiva.
- **Eventos:** ninguno.

## 3. Modelo de datos del módulo

**Ninguno.** `ms-dashboard` no tiene base de datos ni entidades: agrega bajo demanda. (No se crea
`db_dashboard`.) El contrato es solo el DTO de respuesta `DashboardResumen`.

## 4. Contrato de API

> Prefijo: `/api/v1/dashboard`. JWT requerido.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/dashboard/resumen` | ver* | — | `DashboardResumen` | 200 |

> *ver = `admin, super_admin, supervisor` (roles con `reportes:ver`).

**`DashboardResumen`** (conteos):
`vehiculosTotal`, `vehiculosDisponibles`, `vehiculosEnAlquiler`, `inmueblesTotal`, `inmueblesDisponibles`,
`inmueblesArrendados`, `alquileresActivos`, `arrendamientosActivos`, `clientesTotal`, `pagosProcesados`,
y `generadoAt` (timestamp).

- **Errores:** formato `{status,error,timestamp}`; el resumen nunca falla por un servicio caído (best-effort → 0).

## 5. Reglas de negocio

1. **Agregación en vivo:** cada KPI se obtiene llamando al listado del servicio correspondiente con `size=1`
   y leyendo `totalElements` (con el filtro de estado pertinente). No se persiste nada.
2. **Token propagado:** el dashboard reusa el JWT del usuario para llamar a los servicios; respeta sus permisos.
3. **Resiliencia:** cada llamada va en `try/catch`; si un servicio falla, su KPI = 0 y el resto se devuelve igual.
4. **Autorización:** solo roles con `reportes:ver` (admin/super_admin/supervisor).

## 6. Mensajería (RabbitMQ)

No aplica.

## 7. Frontend (`features/dashboard`)

- **Rutas (lazy):** `/dashboard` (panel), `authGuard`. Enlace en el shell (visible con `reportes:ver`).
- **Componentes:** `Dashboard` (tarjetas de KPI agrupadas por dominio: Flota, Inmuebles, Operaciones,
  Clientes/Pagos; barras CSS simples para disponibilidad). Carga vía servicio HTTP (signal), sin NgRx
  (una sola lectura). Gateado con `*appHasPermiso('reportes:ver')`.
- **Servicio:** `DashboardService.resumen()`.

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`; 6 clients `@InjectMock`):**
1. `GET /dashboard/resumen` con rol válido → 200 y KPIs calculados desde los mocks (p. ej. vehiculosDisponibles).
2. Sin rol (`agente_*` sin reportes) → 403; sin auth → 401.
3. Resiliencia: un client lanza excepción → su KPI = 0, el resto se devuelve.

**Frontend (vitest):** `DashboardService` (HTTP), `Dashboard` (render de tarjetas con un resumen mock).

**Smoke E2E (UI → API → DB):** login `admin.demo` → `GET /api/v1/dashboard/resumen` vía Traefik →
KPIs coherentes (totales ≥ 0; refleja datos creados en módulos previos). 403 con rol sin `reportes:ver`.

**Conteo acumulado esperado:** 168 actuales → +~4 backend +~3 front → **suite ≈ 175** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [x] Estructura `com.rental.dashboard` **sin** JPA/Flyway/datasource; 6 REST clients (token propagado).
- [x] `DashboardService` (agregación best-effort) + `DashboardResource` `/api/v1/dashboard/resumen` con `@RolesAllowed`, OpenAPI.
- [x] DTO `DashboardResumen`; manejo de errores.
- [x] `application.properties` (8091, OIDC, 6 REST clients; **sin** datasource), `Dockerfile`, compose + Traefik.
- [x] Cliente Keycloak `ms-dashboard` creado vía API admin; `mvn test` verde (4/4); levanta en Docker.

### Frontend
- [x] `features/dashboard` (tarjetas de KPI), ruta lazy + guard, enlace en shell gateado por `reportes:ver`.
- [x] `DashboardService`; `ng build` + `ng lint` limpios; tests vitest en verde (66/66 suite completa).

### Integración
- [x] Smoke E2E (resumen agregado vía Traefik con datos reales) + 403 sin permiso (cubierto en tests backend).
- [x] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #12 y `lessons.md` actualizados.
- [x] **Cierre del proyecto:** `PROGRESS.md` con los 12 módulos (tras GATE 2).

### Verificación (2026-06-18)
- **Backend** `ms-dashboard`: `mvn test` → **4/4** (agrega KPIs desde 6 clients mockeados, 401, 403 sin rol,
  resiliencia best-effort ante servicio caído).
- **Frontend**: `ng lint` limpio · vitest **66/66** (incl. servicio 1 + componente 2 del módulo).
- **E2E** `infrastructure/smoke-dashboard.ps1` (Traefik :80, token real): **5/5** — resumen 200 con `generadoAt`,
  KPIs no negativos, coherencia (disponibles ≤ total), refleja datos reales (veh 1 / inm 3 / cli 3 / arr 2).
- **Infra:** cliente Keycloak `ms-dashboard` creado vía API admin; añadido a `realm-export.json`. Servicio
  **stateless** (sin `db_dashboard`).

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
- **Stateless** (sin `db_dashboard`): agrega en vivo vía REST; no persiste.
- **Permiso `reportes:ver`** (ya en el seed) para el gateo (front con `*appHasPermiso`, back con roles equivalentes).
- **Cliente Keycloak `ms-dashboard` por API admin** (mismo patrón que M09/M10).

**Decisiones resueltas en GATE 1 (2026-06-18):**
1. ✅ **Stateless agregador** (sin `db_dashboard`): agrega en vivo vía REST; no persiste.
2. ✅ **Tarjetas KPI + barras CSS** (sin librería de gráficos).
3. ✅ **Nueva pestaña `/dashboard`** (se conserva la página de Inicio).

**Preguntas abiertas pendientes:** ninguna.
