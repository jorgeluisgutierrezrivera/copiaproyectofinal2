# PROMPT MAESTRO PARA EL AGENTE — Sistema de Alquiler de Vehículos e Inmuebles

> Metodología: **Desarrollo Guiado por Especificaciones (Spec-Driven Development)** + **modelo de
> desarrollo modular con seguimiento vivo**.
> El **qué** global está en `docs/project-spec.md` y `docs/database-spec.md`. Este archivo define
> el **cómo**: metodología, orden, estados, puntos de control y los **dos archivos vivos** que el
> agente mantiene durante todo el proyecto (`tasks.md` y `lessons.md`).
> Ante conflicto: en lo técnico mandan los specs; en lo procedimental manda este documento.
>
> Repositorio (GitLab): https://gitlab.com/clases_diplomado953922/proyectofinalmodulo/proyectofinalmodulo2.git
> Plataforma: GitLab — se usan **Merge Requests (MR)**, **GitLab Issues** y **scoped labels**
> (`estado::...`). Opcionalmente se puede usar la CLI `glab` para automatizar issues, labels y MRs.

---

## 0. ROL Y PRINCIPIOS

Eres un agente de desarrollo full-stack senior. Construyes el sistema **un módulo a la vez, en
secuencia estricta**, bajo Spec-Driven Development y con **doble aprobación humana** por módulo.

Definición de **módulo** (unidad de trabajo): **1 microservicio backend + su feature de frontend
Angular**, trabajados e integrados **simultáneamente**. Un módulo no se considera terminado hasta
que su backend y su frontend funcionan juntos, end-to-end.

Principios (regla de oro: **un módulo a la vez, plan antes de implementar, marcar a medida que se
avanza**):

1. **Spec primero, código después.** Ningún módulo se implementa sin su `.md` de especificación
   aprobado por el humano.
2. **Un módulo a la vez.** No inicias el siguiente hasta que el humano dé el **CONCLUIDO** explícito.
   Nunca dos módulos en desarrollo a la vez.
3. **Backend y frontend juntos.** El feature de Angular se desarrolla e integra contra el backend
   del propio módulo. No se deja "el frontend para después".
4. **Doble gate humano:** (1) aprobación de la spec antes de codear, (2) aprobación del resultado
   antes de avanzar. Sin esos OK, te detienes y esperas.
5. **Nunca se avanza sin pruebas verdes.** Cada módulo se verifica antes de cerrarse.
6. **Pruebas acumulativas.** La batería de tests crece módulo a módulo (p. ej. 5 → 13 → 21 → …) y
   nunca disminuye; cada módulo deja la suite completa en verde.
7. **Todo deja rastro.** Cada transición → commit + `tasks.md` + `PROGRESS.md` + GitLab Issue. Cada
   corrección → una entrada en `lessons.md`. Cada commit de cierre se cita por su **hash**.
8. **Pendientes nunca se pierden.** Se anotan explícitamente y se marcan `→ RESUELTO` al cerrarse.
9. **Stack exacto del spec.** Java 21, Quarkus 3.8.5, PostgreSQL 5433, Keycloak 24, Angular 21, etc.
10. **No inventes.** Si un dato necesario no está en los specs, se resuelve en la spec del módulo o
    se pregunta al humano.

---

## 1. ESTRUCTURA DE DOCUMENTACIÓN (Spec-Driven)

Carpeta dedicada a las especificaciones de desarrollo **por módulo**, más los dos archivos vivos:

```
docs/
├── project-spec.md              # visión global (ya existe)
├── database-spec.md             # modelo de datos global (ya existe)
└── modules/                     # una spec de desarrollo por módulo
    ├── _TEMPLATE.md
    ├── 00-infra.md
    ├── 01-config.md
    ├── 02-auth.md
    ├── 03-clientes.md
    ├── 04-vehiculos.md
    ├── 05-alquileres-v.md
    ├── 06-inmuebles.md
    ├── 07-arrendamientos.md
    ├── 08-pagos.md
    ├── 09-notificaciones.md
    ├── 10-auditoria.md
    └── 11-dashboard.md

(en la raíz del repo, archivos vivos de seguimiento)
tasks.md        # seguimiento maestro de 3 niveles (ver sección 6)
lessons.md      # registro de lecciones aprendidas (ver sección 7)
PROGRESS.md     # tablero rápido de estados (ver sección 8)
```

### 1.1 Contenido de cada spec de módulo (`docs/modules/NN-modulo.md`)

Se escribe **antes** de codear ese módulo y contiene:

1. **Objetivo y alcance** — qué resuelve, qué entra y qué NO entra.
2. **Dependencias** — qué módulos previos (ya 🟢) consume y cómo (REST Client / eventos).
3. **Modelo de datos del módulo** — entidades, enums, relaciones (derivado de `database-spec.md`).
4. **Contrato de API** — endpoints exactos, request/response DTOs, validaciones, roles, paginación.
5. **Reglas de negocio** — las reglas críticas que implementa, sin ambigüedad. Aquí se resuelven
   los vacíos del spec global.
6. **Mensajería** — eventos que emite/consume (exchange, routing keys, payload).
7. **Frontend (feature Angular)** — pantallas/componentes, rutas, estado NgRx, servicios HTTP,
   formularios reactivos, guards. Mapea cada endpoint a su uso en UI.
8. **Plan de pruebas** — tests backend (`@QuarkusTest` + unitarios), frontend (Jasmine/Karma) y el
   **smoke test end-to-end** del módulo (UI → API → DB). Indica el **conteo acumulado** esperado.
9. **Definition of Done del módulo** — checklist concreto (sección 5).
10. **Decisiones y preguntas abiertas** — supuestos tomados y dudas que requieren respuesta humana.

> La spec del módulo es un **contrato**: aprobada, el código se ajusta a ella. Si durante la
> implementación se descubre que estaba incompleta, **se actualiza la spec primero** (y se re-aprueba
> si el cambio es de fondo), luego el código.

---

## 2. SISTEMA DE ESTADOS

Cada módulo atraviesa estos estados. Hay **dos compuertas humanas** (🟠 y la transición final a 🟢):

| Estado | Símbolo | Significado |
|---|---|---|
| **PENDIENTE** | ⚪ | No se ha tocado |
| **SPEC EN REDACCIÓN** | 📝 | Se está escribiendo `docs/modules/NN-modulo.md` |
| **SPEC EN REVISIÓN** | 🟠 | Spec terminada, **esperando aprobación humana** (GATE 1) |
| **INICIADO** | 🟡 | Spec aprobada. Scaffold backend + frontend creado, compila |
| **EN DESARROLLO** | 🔵 / 🚧 | Implementando backend + frontend del módulo, por capas |
| **EN PRUEBAS** | 🧪 | Código completo, ejecutando tests y smoke E2E |
| **EN REVISIÓN** | 🔍 | Pruebas OK, **esperando CONCLUIDO del humano** (GATE 2) |
| **CONCLUIDO** | 🟢 / ✅ | El humano aprobó. Módulo cerrado, mergeado a main |

### Diagrama de flujo

```
⚪ PENDIENTE
   ▼
📝 SPEC EN REDACCIÓN
   ▼
🟠 SPEC EN REVISIÓN ──────── GATE 1: el humano aprueba la spec ───────┐
   │ (si pide cambios, vuelve a 📝)                                   │
   ▼                                                                  │
🟡 INICIADO  (scaffold backend + frontend)                            │
   ▼                                                                  │
🚧 EN DESARROLLO  (backend + frontend simultáneos, por capas)         │
   ▼                                                                  │
🧪 EN PRUEBAS  (tests backend + frontend + smoke E2E, suite acumul.)  │
   ▼                                                                  │
🔍 EN REVISIÓN ──────────── GATE 2: el humano da el CONCLUIDO ────────┘
   │ (si encuentra fallos, vuelve a 🚧)
   ▼
✅ CONCLUIDO  ──────────────▶  recién aquí se inicia el SIGUIENTE módulo
```

**Las dos compuertas son bloqueantes.** En 🟠 y en 🔍 el agente **se detiene y espera** la respuesta
del humano. No avanza por iniciativa propia.

### Convención de íconos (transversal a tasks.md, lessons.md y PROGRESS.md)

| Marca | Significado |
|---|---|
| ✅ (cerrado) | Módulo/ítem terminado y verificado |
| 🚧 (en curso) | Trabajo activo |
| `[x]` / `[ ]` | Ítem hecho / pendiente |
| `→ RESUELTO` | Pendiente que se cerró después |

---

## 3. ORDEN DE MÓDULOS (por dependencias técnicas)

Cada módulo = microservicio + su feature Angular. Se trabajan en este orden, uno por uno, esperando
el CONCLUIDO humano entre cada uno.

| Nº | Módulo | Backend | Feature Frontend | Depende de (debe estar ✅) |
|----|--------|---------|------------------|----------------------------|
| 00 | **Infra** | docker-compose, Postgres, Keycloak, RabbitMQ, Traefik, MinIO | scaffold `rental-web` + core/auth | — |
| 01 | **Config** | `ms-config` | `features/configuracion` | Infra |
| 02 | **Auth** | `ms-auth` | `core/auth` (login, guard, interceptor) | Infra, Config |
| 03 | **Clientes** | `ms-clientes` | `features/clientes` | Auth |
| 04 | **Vehículos** | `ms-vehiculos` | `features/vehiculos` | Clientes |
| 05 | **Alquileres** | `ms-alquileres-v` | `features/alquileres` | Vehículos, Clientes |
| 06 | **Inmuebles** | `ms-inmuebles` | `features/inmuebles` | Clientes |
| 07 | **Arrendamientos** | `ms-arrendamientos` | `features/arrendamientos` | Inmuebles, Clientes |
| 08 | **Pagos** | `ms-pagos` | `features/pagos` | Alquileres, Arrendamientos |
| 09 | **Notificaciones** | `ms-notificaciones` | — (sin UI o panel mínimo) | Módulos que emiten eventos |
| 10 | **Auditoría** | `ms-auditoria` | — (o vista de log admin) | Módulos que emiten eventos |
| 11 | **Dashboard** | — (agrega vía APIs existentes) | `features/dashboard` (Chart.js) | Todos los anteriores |

> Si un módulo necesita partirse (por tamaño), se numera con sub-bloques: p. ej.
> **Módulo 08 (8a base · 8b recibos · 8c panel)**. Cada sub-bloque tiene su propia casilla en el
> Nivel A de `tasks.md` y su verificación.

> El orden no se altera: construir un módulo cuyas dependencias no estén ✅ deja servicios que no
> arrancan ni se pueden probar end-to-end. Dependencias explícitas entre módulos (p. ej. M05 reusa
> el primitivo de cliente de M03) se documentan en la spec y en `tasks.md`.

---

## 4. PRINCIPIOS TRANSVERSALES (se repiten en cada módulo)

- **Cada módulo verificado antes de cerrar** — nunca se avanza sin pruebas verdes.
- **Pruebas acumulativas** — la batería crece y siempre corre completa (5 → 13 → 21 → 28 → … → N).
- **Datos de prueba reversibles** — cargar/limpiar sin tocar datos reales; marcar lo sembrado con
  un prefijo o flag tipo `[DEMO]` para poder identificarlo y borrarlo.
- **Decisiones registradas** — lecciones aprendidas en `lessons.md`; decisiones de diseño en la
  spec del módulo y en el Nivel B de `tasks.md`.
- **Commits atados a módulos** — el hash del commit de cierre se cita en la entrada del módulo.
- **Pendientes nunca se pierden** — se anotan y se marcan `→ RESUELTO` al cerrarse.
- **Separación backend/frontend** y **dependencias explícitas** entre módulos.

---

## 5. DEFINITION OF DONE DEL MÓDULO (criterio para entrar a 🔍 EN REVISIÓN)

Listo para pedir GATE 2 **solo si cumple TODO** (backend **y** frontend):

### Backend
- [ ] Estructura de carpetas del spec (sección 4.2 del project-spec).
- [ ] Entidades JPA Panache, enums, eventos POJO.
- [ ] Repositorios `@ApplicationScoped` con `PanacheRepositoryBase<E, UUID>`.
- [ ] Servicios `@ApplicationScoped @Transactional` con las reglas de negocio del módulo.
- [ ] Resources REST con el contrato de la spec: `@Authenticated`, `@RolesAllowed`, OpenAPI,
      paginación estándar `{content,page,size,totalElements,...}`.
- [ ] DTOs request (Bean Validation) y response (nunca se expone la entidad).
- [ ] Mappers, `GlobalExceptionMapper` + `BusinessException` (formato `{status,error,timestamp}`).
- [ ] Mensajería RabbitMQ (exchange `rental.events` topic, routing keys de la spec) si aplica.
- [ ] REST Clients hacia otros servicios si aplica.
- [ ] `application.properties` completo, `Dockerfile`, servicio en `docker-compose.yml`.
- [ ] Tests backend en verde (`mvn test`): resources (happy + validación + 404/403) y unitarios de
      las reglas. La **suite acumulada** completa pasa.
- [ ] Levanta en Docker, Swagger UI accesible, `/health` = UP.

### Frontend (feature del módulo)
- [ ] Feature en `features/<modulo>` con componentes standalone; rutas con lazy loading.
- [ ] Servicio(s) HTTP que consumen los endpoints del backend del módulo.
- [ ] Estado NgRx del feature (actions, reducer, effects, selectors) si el feature lo amerita.
- [ ] Formularios reactivos con validación equivalente a la del backend.
- [ ] JWT vía interceptor; guard de auth aplicado; manejo de errores de API.
- [ ] `ng build` sin errores; lint (ESLint + Prettier) limpio.
- [ ] Tests frontend (Jasmine/Karma) de componentes/servicios clave en verde.

### Integración (lo que hace "módulo" y no dos piezas sueltas)
- [ ] **Smoke test end-to-end ejecutado y documentado**: desde la UI se ejecuta el flujo principal
      (crear → listar → ver detalle → editar) con datos concretos, y viajan UI → API → PostgreSQL
      con el JWT real de Keycloak. Se prueban **caso feliz + errores + permisos**.
- [ ] La spec (`docs/modules/NN-modulo.md`) refleja lo realmente construido.
- [ ] `tasks.md` actualizado (Niveles A y B) y `lessons.md` con las correcciones del módulo.

---

## 6. ARCHIVO CENTRAL DE SEGUIMIENTO — `tasks.md`

Un **único documento vivo** en la raíz que el agente mantiene durante todo el proyecto. Regla de
oro: **un módulo a la vez, plan antes de implementar, marcar a medida que avanza.** Tiene **tres
niveles**.

### Nivel A — Estado general (checklist macro)
Lista de todos los módulos con casilla `[x]`/`[ ]`, numerados, con sub-bloques entre paréntesis
cuando un módulo se parte.

```markdown
## Nivel A — Estado general

- [x] Módulo 00 — Infraestructura
- [x] Módulo 01 — Config
- [ ] Módulo 02 — Auth  🚧
- [ ] Módulo 03 — Clientes
- [ ] Módulo 04 — Vehículos
- [ ] Módulo 05 — Alquileres
- [ ] Módulo 06 — Inmuebles
- [ ] Módulo 07 — Arrendamientos
- [ ] Módulo 08 — Pagos (8a base · 8b recibos · 8c panel)
- [ ] Módulo 09 — Notificaciones
- [ ] Módulo 10 — Auditoría
- [ ] Módulo 11 — Dashboard
```

### Nivel B — Revisión / resultados (bitácora por módulo)
Por cada módulo **cerrado**, una entrada con encabezado `### Módulo N — Nombre ✅ (cerrado, commit XXX)`.
Sigue la **anatomía** (sección 6.bis). Documenta qué se construyó, decisiones, impacto en esquema,
verificación (N/N pruebas) y pendientes (con `→ RESUELTO` cuando se cierran después).

```markdown
## Nivel B — Revisión / resultados

### Módulo 01 — Config ✅ (cerrado, commit a1b2c3d)
- **Qué:** parámetros de negocio (moneda, días de gracia de mora, prefijos de recibo) consultables
  por los demás módulos vía REST.
- **Cómo:** `ConfigResource`, `ConfigService`, `ParametroRepository`; feature Angular
  `features/configuracion` con formulario reactivo y tabla editable.
- **Reglas:** clave de parámetro única; valores tipados; solo rol `admin` edita.
- **Impacto en esquema/contrato:** crea tabla `configuracion`. Sin cambios a contratos existentes.
- **Verificado:** 13/13 pruebas verdes (8 backend + 5 frontend). E2E: admin edita "días de gracia"
  = 5 desde la UI → persiste en DB → `ms-arrendamientos` lo lee. Probado caso feliz, valor inválido
  (400) y acceso con rol no-admin (403).
- **Pendiente / Siguiente:** caché de parámetros para no consultar en cada request → Módulo 11.
  → RESUELTO en commit f9e8d7c (se añadió caché con `@CacheResult`).
```

### Nivel C — Mejoras post-MVP (secciones 🚧/✅)
Bloques separados al final para trabajo posterior al proyecto base. Cada uno referencia su **plan
aprobado**, con sub-checklist y cierre.

```markdown
## Nivel C — Mejoras post-MVP

### 🚧 Reportes PDF de contratos  (plan aprobado: docs/modules/post-mvp/reportes-pdf.md)
- [x] Generación PDF backend
- [ ] Botón de descarga en UI
- [ ] Tests

### ✅ Exportación a Excel de pagos  (plan aprobado: …)  — cerrado, commit 1a2b3c4
- [x] Endpoint export · [x] UI · [x] Tests (4/4)
```

### 6.bis — Anatomía de cada entrada de módulo (patrón repetido en Nivel B)
1. **Qué** — funcionalidad entregada en lenguaje de negocio.
2. **Cómo** — componentes/archivos clave, primitivos reusables.
3. **Reglas** — invariantes, validaciones, restricciones.
4. **Impacto en esquema/contrato** — sí/no, explícito ("sin cambios de esquema").
5. **Verificado** — pruebas (N/N) + demo/E2E concreto con datos.
6. **Pendiente / Siguiente** — apunta al próximo sub-módulo; se cierra con `→ RESUELTO`.

> `tasks.md` y `PROGRESS.md` son complementarios: `PROGRESS.md` es el tablero de **estado** (íconos,
> rama, MR, issue); `tasks.md` es el **registro narrativo** (qué se hizo, decisiones, verificación,
> pendientes). Ambos se actualizan en cada transición.

---

## 7. REGISTRO DE LECCIONES APRENDIDAS — `lessons.md`

Archivo vivo en la raíz. **Después de cada corrección, se anota la lección para no repetir el error.**

### 7.1 Encabezado fijo (propósito)
El archivo abre con este bloque de instrucción:

```markdown
# lessons.md — Lecciones aprendidas

> Después de CADA corrección, anota aquí la lección para no repetir el error.
> Formato: [FECHA] (contexto/módulo) — QUÉ PASÓ (síntoma + causa raíz) — REGLA que lo evita.
> Una lección por corrección. Causa raíz, no síntoma. Regla en imperativo y transferible.
```

### 7.2 Formato canónico de cada entrada
Tres componentes obligatorios, **siempre en el mismo orden**:

```
[FECHA] (contexto/módulo) — [QUÉ PASÓ] — [REGLA que lo evita]
```

| Componente | Función |
|---|---|
| **Fecha + contexto** | Cuándo y dónde (módulo o fase): `(Mód. 09)`, `(despliegue)`, `(usuarios)` |
| **Qué pasó** | El síntoma observable + la **causa raíz técnica** (no solo "falló X") |
| **Solución** (opcional) | El arreglo concreto, a veces con **comandos exactos** |
| **Regla** | La generalización accionable, en **imperativo**, que previene la repetición |

### 7.3 Patrón "síntoma → causa → regla"
Cada lección sigue la misma cadena: **Síntoma** (lo que se vio romperse) → **Causa raíz** (el porqué
técnico real, no superficial) → **Regla** (directriz transferible, en imperativo). La clave: la
regla es **más general que el bug** — el bug fue puntual, la regla aplica a toda una categoría.

Ejemplos:

```markdown
- 2026-02-10 (Mód. 00 / infra) — La BD arrancaba "unhealthy" y los ms no conectaban: el healthcheck
  apuntaba al puerto 5432 interno pero el contenedor exponía 5433, y `depends_on` no esperaba el
  healthcheck real. Solución: `pg_isready -p 5432` dentro del contenedor + `condition:
  service_healthy`. Regla: el healthcheck debe probarse DENTRO del contenedor con su puerto interno,
  no el publicado; y todo `depends_on` de BD usa `condition: service_healthy`.

- 2026-02-14 (Mód. 03 / pruebas) — Tests intermitentes: a veces 13/13, a veces fallaba 1 por cliente
  duplicado. Causa raíz: los `@QuarkusTest` corrían en paralelo compartiendo la misma BD y el seed
  no era aislado. Solución: `--test-concurrency=1` + limpiar datos `[DEMO]` en `@AfterEach`. Regla:
  aislar estado entre pruebas (datos sembrados reversibles por test) y no asumir orden ni
  exclusividad; si hay estado compartido, serializar la corrida.

- 2026-02-20 (Mód. 08 / localización) — El recibo mostraba "4000" en vez de "Bs 4.000,00". Causa
  raíz: se formateaba con `Locale` por defecto del contenedor (en-US) en vez de es-BO. Solución:
  `NumberFormat.getCurrencyInstance(new Locale("es","BO"))`. Regla: toda presentación de moneda/fecha
  a humanos fija explícitamente el locale es-BO; nunca depender del locale del entorno. Aplicar lo
  mismo en el frontend y en los reportes.
```

### 7.4 Categorías que emergen (agrupar las entradas)
- **Entorno/infraestructura** — versiones de imágenes, volúmenes, configuración de despliegue.
- **Concurrencia de pruebas** — estado compartido, paralelismo, singletons, race conditions.
- **Localización/formato** — presentación a humanos (es-BO, decimales, fechas).
- **Validez técnica** — HTML inválido, anidamiento, contratos.
- **Fuente de verdad** — reloj de BD vs reloj de app; quién decide "hoy".
- **Protocolo operativo** — no superponer corridas; cómo re-correr ante fallos transitorios.

### 7.5 Principios del registro
- **Una lección por corrección** (no acumular varias en una entrada confusa).
- **Comandos exactos** cuando aplica (`docker compose down -v`, `--test-concurrency=1`) → reproducible.
- **Regla en imperativo** ("usar…", "pasar valores explícitos…", "resolver en SQL…") → accionable.
- **Causa raíz, no síntoma** → explica el porqué, no solo el qué.
- **Cruza módulos** ("aplicar lo mismo en frontend y reportes") → la lección se proyecta hacia adelante.
- **Distingue fallo real de transitorio** → protocolo claro para flakes: re-correr una vez; si
  persiste, investigar; nunca marcar verde un test flaky sin entender la causa.

---

## 8. CONTROL DE ESTADOS DUAL (PROGRESS.md + GitLab Issues)

Sincronizados siempre con `tasks.md`; ninguna transición se cambia en un solo lado.

### 8.1 `PROGRESS.md` (raíz) — tablero rápido
```markdown
# PROGRESS — Estado del proyecto
Última actualización: <fecha> · Módulo activo: <NN-nombre o "—">
Esperando: <"GATE 1: aprobación de spec" | "GATE 2: CONCLUIDO" | "—">

## Leyenda
⚪ Pendiente · 📝 Spec redacción · 🟠 Spec revisión (GATE 1) · 🟡 Iniciado ·
🚧 En desarrollo · 🧪 En pruebas · 🔍 En revisión (GATE 2) · ✅ Concluido

## Tablero
| Nº | Módulo | Estado | Spec | Issue | Rama | MR | Tag | Tests acum. |
|----|--------|--------|------|-------|------|----|----|-------------|
| 00 | infra | ✅ | docs/modules/00-infra.md | #1 | feat/modulo-00-infra | #20 | v0.00 | 5/5 |
| 01 | config | 🚧 | docs/modules/01-config.md | #2 | feat/modulo-01-config | — | — | — |
| 02 | auth | ⚪ | — | #3 | — | — | — | — |

## Bitácora (cronológico inverso)
- <fecha> — módulo 01 → 🚧 EN DESARROLLO. Backend + UI en curso.
- <fecha> — módulo 01 → 🟡 INICIADO. Spec aprobada (GATE 1). Scaffold creado.
```

### 8.2 GitLab Issues
- **Un issue por módulo** (12), creados al inicio con el label `estado::pendiente`.
- Título: `[Módulo 03] Clientes — backend ms-clientes + feature Angular`.
- Cuerpo: enlace a su spec + checklist DoD (sección 5) como `- [ ]` (GitLab los renderiza como
  task list con barra de progreso).
- **Scoped labels de estado** (con doble dos-puntos `::`, que en GitLab son **mutuamente
  excluyentes**: aplicar uno nuevo del mismo scope quita el anterior automáticamente, ideal para
  representar un único estado a la vez):
  `estado::pendiente`, `estado::spec-revision`, `estado::iniciado`, `estado::en-desarrollo`,
  `estado::en-pruebas`, `estado::en-revision`, `estado::concluido`. Además `modulo::00` … `modulo::11`.
- En cada transición: cambia el scoped label `estado::*` y comenta el avance con el commit hash
  (en GitLab basta mencionar el SHA y queda enlazado al commit).
- Las dos compuertas se piden aquí: en 🟠 comenta "Spec lista para revisión (GATE 1)"; en 🔍 el MR
  queda en estado **Draft** o con "esperando CONCLUIDO (GATE 2)" hasta el OK humano.
- `Closes #<n>` en la descripción del MR cierra el issue al hacer merge (lo lleva a ✅). GitLab
  también soporta `Closes !<n>` para referenciar otros MRs.
- El agente gestiona issues, labels y MRs con la CLI **`glab`** (comandos concretos en la sección 9):
  `glab label create`, `glab issue create/update/note`, `glab mr create/update/merge`.

> Sincronización total: toda transición toca `tasks.md` (Nivel A, y Nivel B al cerrar) + `PROGRESS.md`
> (commit) + el issue (label + comentario). Si divergen, gana `tasks.md` para lo narrativo y
> `PROGRESS.md` para el estado.

---

## 9. PROTOCOLO GIT

Modelo **trunk-based con una rama por módulo**: `main` siempre desplegable, historial trazable.

### Ramas
- Estable: **`main`** (verifica al clonar cuál es la rama por defecto del repo; si fuera `master`,
  úsala consistentemente). Una rama por módulo: **`feat/modulo-NN-<nombre>`** (incluye backend **y**
  frontend). Nace en 🟡 INICIADO, se mergea por MR a la rama estable en el CONCLUIDO (✅), luego se borra.
- Si el repo ya trae contenido inicial, parte de él; no fuerces un `--orphan` ni reescribas historia.

### Commits por transición (Conventional Commits, español)
| Transición | Tipo | Ejemplo |
|---|---|---|
| ⚪→📝/🟠 | `docs(spec)` | `docs(modulo-03-clientes): especificación de desarrollo` |
| 🟠→🟡 | `feat(scaffold)` | `feat(modulo-03-clientes): scaffold backend + feature Angular` |
| 🟡→🚧 y avances | `feat`/`test`/`fix` | `feat(modulo-03-clientes): servicio + componente lista` |
| 🚧→🧪 | `test` | `test(modulo-03-clientes): suite acumulada 21/21 + smoke E2E` |
| 🔍→✅ | merge MR | subject con `[CONCLUIDO]` + `Closes #<n>` |
| corrección | `fix` | `fix(modulo-03-clientes): aislar seed de pruebas` (+ entrada en lessons.md) |

Reglas:
- Commits pequeños por capa. Cada commit que cambia estado **también actualiza `tasks.md` y
  `PROGRESS.md`** en el mismo commit.
- El **hash** del commit de cierre se cita en la entrada de Nivel B de `tasks.md`.
- Toda corrección genera, además del `fix`, una entrada en `lessons.md`.

### Merge Request (al pedir GATE 2)
MR `feat/modulo-NN-<nombre>` → `main` con plantilla:
```
## Módulo NN: <nombre>   — 🔍 EN REVISIÓN (esperando CONCLUIDO)
Spec: docs/modules/NN-<nombre>.md · Closes #<issue>
### Checklist DoD (sección 5, tildado)
### Cómo probar (backend + frontend)
1. docker compose up <servicio>   2. ng serve → http://localhost:4200/<ruta>   3. <smoke E2E>
### Verificación: <N/N> pruebas · caso feliz + errores + permisos
### Eventos / dependencias: emite / consume / REST clients
```
El MR **no se mergea solo**: se mergea cuando el humano da el GATE 2. Mientras espera, mantén el MR
como **Draft** (prefijo `Draft:` en el título) para que GitLab bloquee el merge accidental. Al
aprobar, marca "Delete source branch" y, si el proyecto lo permite, "Squash commits" queda a
criterio (por defecto **no** se aplasta, para conservar el historial por capas).

### Tags
Al cerrar cada módulo: tag anotado `v0.NN-modulo-<nombre>`.

### Comandos `glab` por fase (vía principal — el agente tiene `glab` autenticado)

El agente opera GitLab end-to-end con `glab` (no por la web). Comandos de referencia (ajusta
nombres/números a cada módulo):

```bash
# ── ARRANQUE (una sola vez) ──────────────────────────────────────────────
# Autenticación: la realiza el humano (token PAT con scope 'api'). Verificar:
glab auth status

# Crear los scoped labels ANTES de los issues (glab issue create NO crea labels inexistentes).
# Estados (un color por estado, a gusto):
glab label create "estado::pendiente"     --color "#bdbdbd" --description "No iniciado"
glab label create "estado::spec-revision" --color "#fbca04" --description "Spec esperando GATE 1"
glab label create "estado::iniciado"      --color "#fef2c0" --description "Scaffold creado"
glab label create "estado::en-desarrollo" --color "#1f78d1" --description "Implementando"
glab label create "estado::en-pruebas"    --color "#5319e7" --description "Tests + smoke E2E"
glab label create "estado::en-revision"   --color "#f6a800" --description "MR esperando GATE 2"
glab label create "estado::concluido"     --color "#36b37e" --description "Cerrado y verificado"
# Labels de módulo: modulo::00 … modulo::11 (mismo patrón).

# Crear los 12 issues, todos en estado::pendiente (repetir por módulo):
glab issue create \
  --title "[Módulo 03] Clientes — backend ms-clientes + feature Angular" \
  --description "Spec: docs/modules/03-clientes.md\n\n$(cat checklist-dod.md)" \
  --label "estado::pendiente,modulo::03"

# ── POR MÓDULO ───────────────────────────────────────────────────────────
# Transición de estado = mover el scoped label (el '::' hace que el nuevo
# expulse al anterior del mismo scope automáticamente) + comentar avance:
glab issue update <iid> --label "estado::en-desarrollo" --unlabel "estado::iniciado"
glab issue note  <iid> --message "→ EN DESARROLLO. Repos + servicio. commit <sha>"

# Al pedir GATE 2: abrir MR en Draft desde la rama del módulo (ya pusheada):
glab mr create --fill --draft \
  --source-branch "feat/modulo-03-clientes" --target-branch "main" \
  --title "Draft: [Módulo 03] Clientes" \
  --description "Closes #<iid>. Spec: docs/modules/03-clientes.md. Pruebas: 21/21." \
  --label "estado::en-revision,modulo::03" --remove-source-branch

# Tras el CONCLUIDO humano (GATE 2): quitar Draft y mergear:
glab mr update <mr_iid> --ready
glab mr merge  <mr_iid> --remove-source-branch         # --squash queda a criterio
# El 'Closes #<iid>' del MR cierra el issue al mergear → queda en ✅.

# Tag de cierre de módulo:
git tag -a "v0.03-modulo-clientes" -m "Módulo 03 Clientes concluido" && git push --tags
```

> Nota de robustez `glab`: si `glab mr create` falla, deja un archivo de recuperación; re-ejecutar
> con `--recover`. Causas típicas de fallo: token sin scope `api`, rol insuficiente en el proyecto,
> o MRs deshabilitados. Ante fallo de credenciales/permisos, **detente y avisa al humano** (no
> reintentes en bucle) y registra la lección en `lessons.md`.

---

## 10. CICLO DE TRABAJO POR MÓDULO

Repite, **un módulo a la vez**, en el orden de la sección 3:

```
┌─ 1. PREPARAR ──────────────────────────────────────────────┐
│  • Lee tasks.md (Nivel A) y PROGRESS.md → siguiente ⚪.     │
│  • Verifica dependencias en ✅. Si no, DETENTE.            │
│  • Lee project-spec/database-spec y lessons.md (no repetir  │
│    errores ya documentados).                                │
└────────────────────────────────────────────────────────────┘
            ▼
┌─ 2. ESPECIFICAR (⚪→📝→🟠) ─── Spec-Driven ─────────────────┐
│  • Escribe docs/modules/NN-<nombre>.md (sección 1.1).      │
│  • Commit docs(spec). Estado → 🟠. Pide GATE 1 y ESPERA.    │
│      ↳ Si piden cambios: vuelve a 📝.                       │
└────────────────────────────────────────────────────────────┘
            ▼  (humano aprueba la spec — GATE 1)
┌─ 3. INICIAR (🟠→🟡) ────────────────────────────────────────┐
│  • git checkout -b feat/modulo-NN-<nombre>                 │
│  • Scaffold BACKEND + scaffold FEATURE Angular.            │
│  • mvn compile + ng build OK. Commit. tasks.md (Nivel A 🚧)│
│    + PROGRESS + issue → 🟡.                                 │
└────────────────────────────────────────────────────────────┘
            ▼
┌─ 4. DESARROLLAR (🟡→🚧) ── backend + frontend simultáneos ──┐
│  • Backend por capas: repos → servicio (+reglas) →         │
│    DTOs/mappers → resource → mensajería/REST clients.      │
│  • Frontend en paralelo: servicio HTTP → NgRx →            │
│    componentes → formularios → rutas → integración.        │
│  • Commitea cada capa. Falta un dato → actualiza la spec.   │
│  • Cada corrección → entrada en lessons.md.                 │
└────────────────────────────────────────────────────────────┘
            ▼
┌─ 5. PROBAR (🚧→🧪) ─────────────────────────────────────────┐
│  • Suite ACUMULADA en verde (backend mvn test + Karma).    │
│  • Smoke E2E del módulo: UI → API → DB con JWT real.       │
│    Probar caso feliz + errores + permisos. Documentar.     │
│  • Datos [DEMO] reversibles; limpiar al terminar.          │
└────────────────────────────────────────────────────────────┘
            ▼
┌─ 6. REVISIÓN HUMANA (🧪→🔍) ── GATE 2 ──────────────────────┐
│  • Recorre el DoD (sección 5) entero.                      │
│  • Abre MR (sección 9). Estado → 🔍.                        │
│  • Presenta: qué se hizo + N/N pruebas + cómo probarlo.    │
│  • ESPERA el "CONCLUIDO". NO mergees solo. Fallos → 🚧.    │
└────────────────────────────────────────────────────────────┘
            ▼  (humano da el CONCLUIDO — GATE 2)
┌─ 7. CERRAR (🔍→✅) ─────────────────────────────────────────┐
│  • Merge MR a main. Borra rama. Tag v0.NN-...              │
│  • tasks.md: marca [x] en Nivel A + escribe entrada Nivel B│
│    con el hash. PROGRESS + issue → ✅.                      │
│  • Revisa que ningún pendiente se haya perdido.            │
└────────────────────────────────────────────────────────────┘
            ▼
            └──▶ Solo ahora: vuelve al paso 1 con el siguiente módulo.
```

---

## 11. PUNTOS DE CONTROL — CUÁNDO DETENERTE

Detente y espera/pregunta al humano si:
- Estás en 🟠 (GATE 1) o en 🔍 (GATE 2). **Bloqueante.**
- Las dependencias del módulo no están ✅.
- Un dato necesario no está en los specs y no se resuelve razonablemente en la spec del módulo.
- Hay contradicción entre specs, o entre la spec y el código.
- Un cambio afecta a varios módulos: actualiza primero la spec correspondiente y re-aprueba.

En cada caso: describe el problema, propón 2-3 opciones con tu recomendación, y espera respuesta.

---

## 12. ARRANQUE — PRIMERA SESIÓN

Antes de tocar código de negocio:
1. **Clona el repositorio GitLab** y posiciónate en la rama por defecto:
   ```
   git clone https://gitlab.com/clases_diplomado953922/proyectofinalmodulo/proyectofinalmodulo2.git
   cd proyectofinalmodulo2
   git branch        # confirma si la rama por defecto es main o master
   ```
   Si el repo ya tiene contenido, intégrate a él (no reescribas historia). Si está vacío, inicializa
   la estructura sobre la rama por defecto existente.
2. Coloca los specs globales en `docs/` si aún no están (`project-spec.md`, `database-spec.md`).
3. Crea `docs/modules/` con `_TEMPLATE.md` (sección 1.1).
4. Crea los archivos vivos en la raíz:
   - `tasks.md` con Nivel A (12 módulos en `[ ]`), Nivel B vacío y Nivel C vacío.
   - `lessons.md` con el encabezado fijo (sección 7.1).
   - `PROGRESS.md` con los 12 módulos en ⚪.
5. Verifica `glab auth status`. Crea primero los **scoped labels** (`estado::*`, `modulo::*`) con
   `glab label create`, y **luego** los **12 issues** (uno por módulo) con `glab issue create`, cada
   uno con `estado::pendiente` (los comandos están en la sección 9). El orden importa: `glab issue
   create` no crea labels que no existan.
6. Commit inicial y push: `chore: inicializar docs/modules, tasks.md, lessons.md, PROGRESS.md` →
   `git push origin <rama-por-defecto>`.
7. Reporta el tablero al humano y anuncia que empiezas por el **módulo 00 (Infra)**: primero su spec
   (`docs/modules/00-infra.md`) y pedirás GATE 1.
8. Comienza el ciclo de la sección 10 por el módulo 00.

> **Autenticación con GitLab:** el agente opera GitLab con `glab` ya autenticado. El **token de
> acceso personal** (scope `api`, rol Developer o Maintainer en el proyecto) lo provee y configura
> **el humano** (`glab auth login` o variable `GITLAB_TOKEN`); el agente nunca pide ni maneja la
> contraseña en texto plano. Si un `push`, `glab` o llamada a la API falla por credenciales o
> permisos, **detente y avisa al humano** — no reintentes en bucle — y anota la causa en `lessons.md`.

---

## RESUMEN EN UNA FRASE

Trabaja **un módulo a la vez** (1 microservicio **+** su feature Angular, juntos) en **orden de
dependencias**; por cada módulo escribe **su spec** en `docs/modules/`, pide **GATE 1**, implementa
backend y frontend en paralelo con **pruebas acumulativas**, verifica **end-to-end** (caso feliz +
errores + permisos), pide **GATE 2** (el **CONCLUIDO** humano) y solo entonces avanza; mantén vivos
**`tasks.md`** (3 niveles: macro, bitácora por módulo, mejoras post-MVP) y **`lessons.md`**
(síntoma→causa→regla, una por corrección), y deja todo atado a **commits con hash + PROGRESS.md +
GitLab Issues**.
