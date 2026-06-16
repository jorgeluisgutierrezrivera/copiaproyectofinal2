# Módulo NN — <Nombre>

> Spec de desarrollo del módulo. Se escribe **antes** de codear y se aprueba en **GATE 1**.
> Una vez aprobada es un **contrato**: el código se ajusta a ella. Si se descubre incompleta
> durante la implementación, **se actualiza la spec primero** (re-aprobando si el cambio es de
> fondo) y luego el código.
>
> Estado actual: ⚪ PENDIENTE · Backend: `ms-<nombre>` · Feature Angular: `features/<nombre>`

---

## 1. Objetivo y alcance

- **Qué resuelve:** <descripción en lenguaje de negocio>.
- **Entra (in scope):**
  - <…>
- **NO entra (out of scope):**
  - <…>

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo NN — <nombre> | REST Client / evento / — |

- **REST Clients que define este módulo:** <interfaz `@RegisterRestClient`, configKey, endpoints> o "ninguno".
- **Eventos que consume de otros módulos:** <routing keys> o "ninguno".

## 3. Modelo de datos del módulo

> Derivado de `docs/database-spec.md`. Solo las tablas propias de este microservicio.

- **Tablas propias:** `<tabla1>`, `<tabla2>` …
- **Entidades JPA:** `<Entidad>` (PanacheEntityBase, PK UUID).
- **Enums del dominio:** `<EnumX>` (mapea al `CREATE TYPE` del schema).
- **Relaciones:** <1─N, 1─1, N─N> y FK lógicas hacia otros servicios (sin FK física cruzada).
- **Constraints relevantes:** <ck_*, UNIQUE, índices>.

## 4. Contrato de API

> Prefijo de rutas: `/api/v1/<recurso>`. Paginación estándar `?page=0&size=20`.

| Método | Ruta | Roles (`@RolesAllowed`) | Request DTO | Response DTO | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/<recurso>` | <roles> | — | `Page<XResponse>` | 200 |
| GET | `/api/v1/<recurso>/{id}` | <roles> | — | `XResponse` | 200/404 |
| POST | `/api/v1/<recurso>` | <roles> | `XRequest` | `XResponse` | 201/400/403 |
| PUT | `/api/v1/<recurso>/{id}` | <roles> | `XRequest` | `XResponse` | 200/400/404 |
| DELETE | `/api/v1/<recurso>/{id}` | <roles> | — | — | 204/404 |

- **Validaciones (Bean Validation) por campo del request:** <@NotNull, @Size, @Pattern…>.
- **Forma de error estándar:** `{ "status", "error", "timestamp" }`.

## 5. Reglas de negocio

> Las reglas críticas que implementa este módulo, **sin ambigüedad**. Aquí se resuelven los vacíos
> del spec global (sección 14 de `project-spec.md` y `database-spec.md`).

1. <regla concreta, con su disparador y su efecto>.
2. <…>

## 6. Mensajería (RabbitMQ)

> Exchange `rental.events` (topic). Omitir si el módulo no usa mensajería.

| Dirección | Routing key(s) | Payload (POJO) | Cuándo |
|---|---|---|---|
| Emite | `<dominio.evento>` | `<XEvent>` | <al ocurrir …> |
| Consume | `<binding-keys>` | `<…>` | <para …> |

## 7. Frontend (feature Angular)

- **Ruta(s) (lazy loading):** `/<ruta>` → `features/<nombre>`.
- **Componentes (standalone):** lista, detalle, formulario, … .
- **Servicio(s) HTTP:** mapea cada endpoint del backend a un método.
- **Estado NgRx (si aplica):** actions, reducer, effects, selectors.
- **Formularios reactivos:** validación equivalente a la del backend.
- **Guards / interceptors:** auth guard, JWT interceptor, manejo de errores de API.

| Endpoint backend | Uso en UI |
|---|---|
| `GET /api/v1/<recurso>` | tabla de listado paginada |
| `POST /api/v1/<recurso>` | formulario de alta |
| … | … |

## 8. Plan de pruebas

- **Backend (`@QuarkusTest` + unitarios):** happy path, validación (400), 404, 403 por rol; tests
  unitarios de las reglas de negocio de la sección 5.
- **Frontend (Jasmine/Karma):** componentes y servicios clave.
- **Smoke test E2E del módulo:** UI → API → PostgreSQL con JWT real de Keycloak
  (crear → listar → ver detalle → editar), probando **caso feliz + errores + permisos**.
- **Conteo acumulado esperado:** anterior `N` → este módulo deja la suite en **`M/M`**.

## 9. Definition of Done del módulo

> Checklist completo en la sección 5 del `AGENT-PROMPT.md`. Resumen tildado al cerrar:

- [ ] Backend: estructura, entidades, repos, servicios, resources, DTOs, mappers, errores, mensajería/REST clients, `application.properties`, `Dockerfile`, servicio en `docker-compose.yml`.
- [ ] Frontend: feature standalone, servicios HTTP, NgRx (si aplica), formularios, guard/interceptor, `ng build` y lint limpios.
- [ ] Tests backend + frontend en verde (suite acumulada) y smoke E2E documentado.
- [ ] Levanta en Docker, Swagger UI accesible, `/health` = UP.
- [ ] `tasks.md` (Niveles A y B), `PROGRESS.md`, issue y `lessons.md` actualizados.

## 10. Decisiones y preguntas abiertas

- **Supuestos tomados:** <…>.
- **Preguntas para el humano (bloqueantes):** <… o "ninguna">.
