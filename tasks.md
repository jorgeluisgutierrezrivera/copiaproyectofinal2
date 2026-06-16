# tasks.md — Seguimiento maestro

> Documento vivo. Regla de oro: **un módulo a la vez, plan antes de implementar, marcar a medida que
> se avanza.** Tres niveles: A (estado general), B (bitácora por módulo cerrado), C (mejoras post-MVP).
> Toda transición toca también `PROGRESS.md` y el GitLab Issue del módulo.

---

## Nivel A — Estado general

- [x] Módulo 00 — Infraestructura  ✅
- [ ] Módulo 01 — Config  🟠 (spec en revisión — GATE 1)
- [ ] Módulo 02 — Auth
- [ ] Módulo 03 — Clientes
- [ ] Módulo 04 — Vehículos
- [ ] Módulo 05 — Alquileres
- [ ] Módulo 06 — Inmuebles
- [ ] Módulo 07 — Arrendamientos
- [ ] Módulo 08 — Pagos
- [ ] Módulo 09 — Notificaciones
- [ ] Módulo 10 — Auditoría
- [ ] Módulo 11 — Dashboard

---

## Nivel B — Revisión / resultados

> Una entrada por módulo **cerrado** (✅), con el hash del commit de cierre. Anatomía:
> Qué · Cómo · Reglas · Impacto en esquema/contrato · Verificado (N/N) · Pendiente/Siguiente.

### Módulo 00 — Infraestructura ✅ (cerrado, commit bfd96a6)
- **Qué:** plataforma base levantable con un `docker compose up`: PostgreSQL, pgAdmin, Keycloak
  (realm `alquileres`), RabbitMQ, MinIO (con buckets), Traefik; y el frontend `rental-web` (Angular 21)
  con autenticación Keycloak lista (`core/auth`) y una pantalla `/inicio` que muestra los roles.
- **Cómo:** `docker-compose.yml` (red `rental-net`, healthchecks, volúmenes) + `infrastructure/`
  (`init-databases.sql` 11 DBs, `realm-export.json`, `traefik.yml`+`dynamic.yml`, `rabbitmq.conf`,
  `smoke-checks.ps1`); frontend con `keycloak.service` (keycloak-js), `auth.guard`, `auth.interceptor`,
  `api-error.interceptor`, `app.config` (router, http+interceptores, NgRx store/effects, animations,
  init Keycloak), shell con logout y feature `inicio`.
- **Reglas:** una red Docker; healthcheck de Postgres con puerto interno + `depends_on: service_healthy`;
  realm idempotente (`--import-realm`); tokens en memoria (no localStorage); secrets vía `.env` (ignorado).
- **Impacto en esquema/contrato:** crea las **11 bases vacías** (sin tablas; el DDL es de cada módulo
  vía Flyway). Define el realm, roles y clients de Keycloak que consumirán todos los módulos.
- **Verificado:** **5/5** smoke checks de plataforma + **5/5** tests front (vitest) + `ng build` dev/prod
  + `ng lint` limpio + **auth E2E** (token `password` de `admin.demo` por client `rental-web` con
  `realm_access.roles = [super_admin]`). MR !1 mergeado a `main`; issue #1 cerrado.
- **Decisiones (GATE 1):** PostgreSQL **5432** / password **1234** (override del spec global);
  **Flyway + `validate`** para el DDL de cada microservicio; enrutamiento **vía Traefik** `/api/v1`;
  **buckets MinIO** (`contratos`, `recibos`, `imagenes`, `documentos`) creados en infra.
- **Divergencias técnicas:** runner de tests del front = **vitest** (default Angular 21, no Karma);
  auth con **keycloak-js** directo (keycloak-angular no necesario en Angular 21).
- **Pendiente / Siguiente:** instalar **JDK 21** antes del Módulo 01 (entorno tiene JDK 17). Prueba
  manual de login en navegador queda a cargo del humano. → Módulo 01 (Config, `ms-config`).

---

## Nivel C — Mejoras post-MVP

> Trabajo posterior al proyecto base. Cada bloque referencia su plan aprobado en
> `docs/modules/post-mvp/<nombre>.md`, con sub-checklist y cierre.

_(vacío)_
