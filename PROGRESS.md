# PROGRESS — Estado del proyecto

Última actualización: 2026-06-18 · Módulo activo: — (12/12 módulos concluidos)
Esperando: ajustes/observaciones post-cierre solicitados por el usuario

## Leyenda
⚪ Pendiente · 📝 Spec redacción · 🟠 Spec revisión (GATE 1) · 🟡 Iniciado ·
🚧 En desarrollo · 🧪 En pruebas · 🔍 En revisión (GATE 2) · ✅ Concluido

## Tablero
| Nº | Módulo | Estado | Spec | Issue | Rama | MR | Tag | Tests acum. |
|----|--------|--------|------|-------|------|----|-----|-------------|
| 00 | infra | ✅ | docs/modules/00-infra.md | #1 | feat/modulo-00-infra | !1 | v0.00-modulo-infra | 5/5 plat · 5/5 front |
| 01 | config | ✅ | docs/modules/01-config.md | #2 | feat/modulo-01-config | !2 | v0.01-modulo-config | 12 back · 9 front |
| 02 | auth | ✅ | docs/modules/02-auth.md | #3 | feat/modulo-02-auth | !3 | v0.02-modulo-auth | 10 back · 16 front |
| 03 | clientes | ✅ | docs/modules/03-clientes.md | #4 | feat/modulo-03-clientes | !5 | v0.03-modulo-clientes | 11 back · 21 front |
| 04 | vehiculos | ✅ | docs/modules/04-vehiculos.md | #5 | feat/modulo-04-vehiculos | !6 | v0.04-modulo-vehiculos | 11 back · 26 front |
| 05 | alquileres-v | ✅ | docs/modules/05-alquileres-v.md | #6 | feat/modulo-05-alquileres-v | !7 | v0.05-modulo-alquileres-v | 11 back · 33 front · E2E 9/9 |
| 06 | inmuebles | ✅ | docs/modules/06-inmuebles.md | #7 | feat/modulo-06-inmuebles | !8 | v0.06-modulo-inmuebles | 12 back · 39 front · E2E 10/10 |
| 07 | arrendamientos | ✅ | docs/modules/07-arrendamientos.md | #8 | feat/modulo-07-arrendamientos | !9 | v0.07-modulo-arrendamientos | 12 back · 46 front · E2E 10/10 |
| 08 | pagos | ✅ | docs/modules/08-pagos.md | #9 | feat/modulo-08-pagos | !10 | v0.08-modulo-pagos | 11 back · 52 front · E2E 7/7 |
| 09 | notificaciones | ✅ | docs/modules/09-notificaciones.md | #10 | feat/modulo-09-notificaciones | !11 | v0.09-modulo-notificaciones | 10 back · 58 front · E2E 7/7 |
| 10 | auditoria | ✅ | docs/modules/10-auditoria.md | #11 | feat/modulo-10-auditoria | !12 | v0.10-modulo-auditoria | 10 back · 63 front · E2E 6/6 |
| 11 | dashboard | ✅ | docs/modules/11-dashboard.md | #12 | feat/modulo-11-dashboard | !13 | v0.11-modulo-dashboard | 4 back · 66 front · E2E 5/5 |

## Bitácora (cronológico inverso)
- 2026-06-18 — Módulo 11 → ✅ CONCLUIDO. MR !13 mergeado a `main` (commit `e31b6ad`), tag `v0.11-modulo-dashboard`, issue #12 cerrado. **🏁 12/12 MÓDULOS CONCLUIDOS — proyecto base completo.**
- 2026-06-18 — Módulo 11 → 🔍 EN REVISIÓN. Backend 4/4, front 66/66, lint OK, **E2E 5/5** (resumen agregado coherente con datos reales). Stateless, cliente Keycloak vía API admin. MR !13 (Draft). **Esperando GATE 2 (último módulo).**
- 2026-06-18 — Módulo 11 → 🟡 GATE 1 APROBADO. Stateless agregador, tarjetas KPI + barras CSS, nueva pestaña /dashboard.
- 2026-06-18 — Módulo 11 → 🟠 SPEC EN REVISIÓN. Escrita `docs/modules/11-dashboard.md` (ms-dashboard, 8091; agregador stateless de KPIs vía REST, gateado por reportes:ver). Módulo final. **Esperando GATE 1.**
- 2026-06-18 — Módulo 10 → ✅ CONCLUIDO. MR !12 mergeado a `main` (commit `55ff9bd`), tag `v0.10-modulo-auditoria`, issue #11 cerrado. Siguiente: Módulo 11 (Dashboard).
- 2026-06-18 — Módulo 10 → 🔍 EN REVISIÓN. Backend 10/10, front 63/63, lint OK, **E2E 6/6** (registrar x2 JSONB → listar filtro → línea de tiempo → detalle diff). Cliente Keycloak vía API admin. MR !12 (Draft). **Esperando GATE 2.**
- 2026-06-18 — Módulo 10 → 🟡 GATE 1 APROBADO. API-driven, gateo por roles, línea de tiempo por registro.
- 2026-06-18 — Módulo 10 → 🟠 SPEC EN REVISIÓN. Escrita `docs/modules/10-auditoria.md` (ms-auditoria, 8089; bitácora central con JSONB datos_ant/datos_nuevo, API-driven). **Esperando GATE 1.**
- 2026-06-18 — Módulo 09 → ✅ CONCLUIDO. MR !11 mergeado a `main` (commit `be44490`), tag `v0.09-modulo-notificaciones`, issue #10 cerrado. Siguiente: Módulo 10 (Auditoría).
- 2026-06-18 — Módulo 09 → 🔍 EN REVISIÓN. Backend 10/10, front 58/58, lint OK, **E2E 7/7** (registrar→enviar→reenviar 409→recordatorios de cuotas→listar). Cliente Keycloak creado vía API admin. MR !11 (Draft). **Esperando GATE 2.**
- 2026-06-18 — Módulo 09 → 🟡 GATE 1 APROBADO. API síncrona simulada, recordatorios de cuotas, gateo por roles.
- 2026-06-17 — Módulo 09 → 🟠 SPEC EN REVISIÓN. Escrita `docs/modules/09-notificaciones.md` (ms-notificaciones, 8088; avisos a clientes, envío simulado; recordatorios de cuotas vía M07). Hallazgo: realm sin cliente notif → crear vía API admin. **Esperando GATE 1.**
- 2026-06-17 — Módulo 08 → ✅ CONCLUIDO. MR !10 mergeado a `main` (commit `da628b5`), tag `v0.08-modulo-pagos`, issue #9 cerrado. Siguiente: Módulo 09 (Notificaciones).
- 2026-06-17 — Módulo 08 → 🔍 EN REVISIÓN. Backend 11/11, front 52/52, lint OK, **E2E 7/7** (pago de cuota → cuota pagada en M07, recibo REC-00001 + 409, anular). MR !10 (Draft). **Esperando GATE 2.**
- 2026-06-17 — Módulo 08 → 🟡 GATE 1 APROBADO. Marca cuota en M07 (best-effort), procesado inmediato, recibos incluidos.
- 2026-06-17 — Módulo 08 → 🟠 SPEC EN REVISIÓN. Escrita `docs/modules/08-pagos.md` (ms-pagos, 8087; pagos genéricos + recibos, transversal a alquileres/arrendamientos; marca cuota pagada en M07). **Esperando GATE 1.**
- 2026-06-17 — Módulo 07 → ✅ CONCLUIDO. MR !9 mergeado a `main` (commit `6be354c`), tag `v0.07-modulo-arrendamientos`, issue #8 cerrado. Siguiente: Módulo 08 (Pagos).
- 2026-06-17 — Módulo 07 → 🔍 EN REVISIÓN. Backend 12/12, front 46/46, lint OK, **E2E 10/10** (crear→cuotas→pagar→cargo→contrato ARR-00001 + 409→inspección→finalizar con sync del inmueble). MR !9 (Draft). **Esperando GATE 2.**
- 2026-06-17 — Módulo 07 → 🟡 GATE 1 APROBADO. Cobro de cuota en M07, mora lazy con ms-config, inspecciones incluidas.
- 2026-06-17 — Módulo 07 → 🟠 SPEC EN REVISIÓN. Escrita `docs/modules/07-arrendamientos.md` (ms-arrendamientos, 8086; paralelo de alquileres con cuotas mensuales; consume inmuebles/clientes/auth/config). **Esperando GATE 1.**
- 2026-06-17 — Módulo 06 → ✅ CONCLUIDO. MR !8 mergeado a `main` (commit `00cd572`), tag `v0.06-modulo-inmuebles`, issue #7 cerrado. Siguiente: Módulo 07 (Arrendamientos).
- 2026-06-17 — Módulo 06 → 🔍 EN REVISIÓN. Backend 12/12, front 39/39, lint OK, **E2E 10/10** (tipos seed, crear, imagen, característica, mantenimiento abre/cierra estado con registrado_por vía ms-auth, PATCH /estado, baja). MR !8 (Draft). **Esperando GATE 2.**
- 2026-06-17 — Módulo 06 → 🟡 GATE 1 APROBADO. Incluir mantenimientos (como M04, registrado_por vía ms-auth), características texto libre, filtros estándar; inspecciones diferidas a M07.
- 2026-06-17 — Módulo 06 → 🟠 SPEC EN REVISIÓN. Escrita `docs/modules/06-inmuebles.md` (ms-inmuebles, 8085; catálogo análogo a vehículos, habilita arrendamientos M07). **Esperando GATE 1.**
- 2026-06-17 — Módulo 05 → ✅ CONCLUIDO. MR !7 mergeado a `main` (commit `9c7767d`), tag `v0.05-modulo-alquileres-v`, issue #6 cerrado. Siguiente: Módulo 06 (Inmuebles).
- 2026-06-17 — Módulo 05 → 🔍 EN REVISIÓN. Backend 11/11 (+ ms-vehiculos 11/11 con `PATCH /kilometraje`), front 33/33, lint OK, **E2E 9/9** (reservar→entregar→completar con cargos automáticos, sync estado/km del vehículo, contrato + 409). Suite 33 front. MR !7 (Draft). **Esperando GATE 2.**
- 2026-06-17 — Módulo 05 → 🟡 GATE 1 APROBADO. Cargos automáticos, contratos con prefijo de ms-config, `PATCH /kilometraje` en ms-vehiculos.
- 2026-06-17 — Módulo 05 → 🟠 SPEC EN REVISIÓN. Escrita `docs/modules/05-alquileres-v.md` (ms-alquileres-v; orquesta clientes/vehiculos/auth/config). **Esperando GATE 1.**
- 2026-06-17 — Módulo 04 → ✅ CONCLUIDO. MR !6 mergeado a `main` (commit `3d5ad83`), tag `v0.04-modulo-vehiculos`, issue #5 cerrado. Correcciones GATE 2: edición carga detalle (fix también en clientes) + UI/campo de imágenes. Siguiente: Módulo 05 (Alquileres).
- 2026-06-17 — Módulo 04 → 🔍 EN REVISIÓN. Backend 11/11, front 26/26, E2E PASS (mantenimiento abre/cierra estado, registrado_por vía ms-auth). Suite 70. **Esperando GATE 2.**
- 2026-06-16 — Módulo 04 → 🟠 SPEC EN REVISIÓN (GATE 1 aprobado: metadato url, mantenimientos con estado, PATCH /estado).
- 2026-06-16 — Módulo 03 → ✅ CONCLUIDO. MR !5 mergeado a `main` (commit `85a6e02`), tag `v0.03-modulo-clientes`, issue #4 cerrado. Siguiente: Módulo 04 (Vehículos).
- 2026-06-16 — Módulo 03 → 🔍 EN REVISIÓN. Backend 11/11, front 21/21, E2E PASS (creado_por vía ms-auth, lista negra, historial). Suite 54. **Esperando GATE 2.**
- 2026-06-16 — Módulo 03 → 🟠 SPEC EN REVISIÓN (GATE 1 aprobado: REST a ms-auth, metadato archivo_url, enums VARCHAR).
- 2026-06-16 — Fix: layout estable de diálogos (MR !4, commit `b44a156`).
- 2026-06-16 — Módulo 02 → ✅ CONCLUIDO. MR !3 mergeado a `main` (commit `40948dc`), tag `v0.02-modulo-auth`, issue #3 cerrado. Siguiente: Módulo 03 (Clientes).
- 2026-06-16 — Módulo 02 → 🔍 EN REVISIÓN. Backend 10/10, front 16/16, E2E PASS (JIT, perfil, sesión). **Esperando GATE 2.**
- 2026-06-16 — Módulo 02 → 🟠 SPEC EN REVISIÓN (GATE 1 aprobado: JIT, core/auth + Usuarios, matriz de permisos).
- 2026-06-16 — Módulo 01 → ✅ CONCLUIDO. MR !2 mergeado a `main` (commit `938e3ae`), tag `v0.01-modulo-config`, issue #2 cerrado. Login en navegador verificado. Siguiente: Módulo 02 (Auth).
- 2026-06-16 — Módulo 01 → 🔍 EN REVISIÓN. Backend 12/12, front 9/9, E2E PASS (vía Traefik, JWT real). Fixes de infra (Postgres 5433, Traefik file provider, issuer Keycloak). **Esperando GATE 2.**
- 2026-06-16 — Módulo 01 → 🟠 SPEC EN REVISIÓN (GATE 1 aprobado: NgRx, solo editar, 403 por @TestSecurity).
- 2026-06-16 — Módulo 00 → ✅ CONCLUIDO. MR !1 mergeado a `main` (commit `bfd96a6`), tag `v0.00-modulo-infra`, issue #1 cerrado. Siguiente: Módulo 01 (Config) — requiere JDK 21.
- 2026-06-16 — Módulo 00 → 🔍 EN REVISIÓN. Scaffold infra + frontend `rental-web` con `core/auth`. Verificado: 5/5 plataforma, 5/5 front, lint OK, auth E2E PASS. **Esperando GATE 2 (CONCLUIDO).**
- 2026-06-16 — Módulo 00 → 🟡/🚧. GATE 1 aprobado (port 5432/pwd 1234, Flyway+validate, Traefik, buckets MinIO). Rama `feat/modulo-00-infra`.
- 2026-06-16 — Módulo 00 → 🟠 SPEC EN REVISIÓN. Escrita `docs/modules/00-infra.md`. **GATE 1.**
- 2026-06-16 — Arranque: repo inicializado y pusheado a `main` (commit `137751f`), `docs/` + archivos vivos, 19 labels y 12 issues (#1–#12) en GitLab.
