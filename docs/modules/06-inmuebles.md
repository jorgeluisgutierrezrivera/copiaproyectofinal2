# Módulo 06 — Inmuebles

> Spec de desarrollo. Se aprueba en **GATE 1** antes de codear.
> Estado actual: 🟠 SPEC EN REVISIÓN · Backend: `ms-inmuebles` (puerto 8085, BD `db_inmuebles`) ·
> Frontend: `features/inmuebles`
>
> Catálogo inmobiliario: tipos de inmueble, inmuebles (con atributos físicos y precio mensual),
> imágenes y características. Es el **análogo inmobiliario del Módulo 04 (Vehículos)** y reutiliza su
> patrón (enums VARCHAR, baja lógica, paginación + filtros, errores, `*appHasPermiso`). Habilita el
> Módulo 07 (Arrendamientos), paralelo al 05 (Alquileres).

---

## 1. Objetivo y alcance

**Qué resuelve:** registro y administración del parque inmobiliario con su **tipo** (Casa, Apartamento,
Local…), **atributos físicos** (área, habitaciones, baños, parqueos, amoblado…), **precio mensual** y
condiciones de **garantía**, **imágenes**, **características** (amenidades) y el **estado operativo**
(`disponible`, `arrendado`, `en_mantenimiento`, `baja`).

**Entra (in scope):**
- `ms-inmuebles` con entidades `TipoInmueble`, `Inmueble`, `ImagenInmueble`, `CaracteristicaInmueble`
  + enum `EstadoInmueble`.
- API: tipos (CRUD ligero), inmuebles (CRUD + búsqueda/filtros), imágenes (metadato), características
  (alta/baja de amenidades), y un endpoint de **cambio de estado** para que `ms-arrendamientos` (M07) lo consuma.
- Regla de baja lógica y transiciones de estado válidas.
- Frontend `features/inmuebles`: lista (filtros) + alta/edición + detalle (imágenes + características),
  y gestión de tipos; UI gateada con `*appHasPermiso`.
- Tests backend (`@QuarkusTest` + `@TestSecurity`) + frontend (vitest) + smoke E2E.

**NO entra (out of scope):**
- Arrendamientos (contratos/cuotas) → Módulo 07 (`ms-arrendamientos`). Aquí solo se expone el estado y
  un endpoint para cambiarlo (igual que M04 hizo para M05).
- **Mantenimientos e inspecciones de inmueble** (`mantenimientos_inmueble`, `inspecciones_inmueble`):
  se difieren a M07/operación o post-MVP (a diferencia de M04, no se incluyen aquí para acotar el catálogo).
- Upload real de imágenes a MinIO (decisión §10): por defecto metadato `url`.
- Mapa interactivo: `latitud/longitud` se guardan como campos numéricos, sin selector geográfico.

## 2. Dependencias

| Depende de (debe estar ✅) | Cómo lo consume |
|---|---|
| Módulo 00 — Infra | BD `db_inmuebles`, Keycloak (cliente `ms-inmuebles`), Traefik, shell + `core/auth` |
| Módulo 02 — Auth | Solo validación de JWT (OIDC). **Sin REST client** (los inmuebles no llevan `creado_por`) |
| Módulo 04 — Vehículos | Reutiliza patrón (catálogo + imágenes + estado); sin dependencia funcional |

- **REST Clients que define:** ninguno (catálogo autónomo; a diferencia de M04, el esquema de inmuebles
  no tiene columna de auditoría `creado_por`, así que no se llama a `ms-auth`).
- **Es consumido por (futuro):** M07 (arrendamientos) consultará el inmueble + disponibilidad y cambiará su estado.
- **Eventos:** ninguno en MVP (posible `inmueble.estado.cambiado` → post-MVP).

## 3. Modelo de datos del módulo

**Tablas propias** (BD `db_inmuebles`, Flyway `V1__init_inmuebles.sql`):
`tipos_inmueble`, `inmuebles`, `imagenes_inmueble`, `caracteristicas_inmueble`.

- **Enum (VARCHAR + `@Enumerated`):** `estado_inmueble` (`disponible|arrendado|en_mantenimiento|baja`).
- **`TipoInmueble`**: nombre (único), descripcion, activo. (Catálogo simple, **sin precios**: el precio es
  por inmueble.)
- **`Inmueble`**: tipoId (FK), nombre (NOT NULL), descripcion, direccion (NOT NULL), ciudad (NOT NULL),
  departamento, pais (def `Bolivia`), latitud, longitud, areaM2, habitaciones (def 0), banos (def 0),
  mediosBanos (def 0), parqueos (def 0), pisos (def 1), amoblado (def false), **precioMes (NOT NULL)**,
  depositoGarantia (def 0), mesesDeposito (def 1), estado (def `disponible`), imagenPrincipalUrl,
  notasInternas, propietarioNombre, propietarioContacto, activo, createdAt, updatedAt.
- **`ImagenInmueble`**: inmuebleId (FK), url, descripcion, orden, createdAt.
- **`CaracteristicaInmueble`**: inmuebleId (FK), caracteristica (texto), createdAt.
- **Seeds:** los 6 `tipos_inmueble` del schema (Casa, Apartamento, Local comercial, Oficina, Bodega, Terreno).

## 4. Contrato de API

> Prefijo: `/api/v1/inmuebles`. JWT requerido. Paginación estándar.

| Método | Ruta | Roles | Request | Response | Códigos |
|---|---|---|---|---|---|
| GET | `/api/v1/inmuebles/tipos` | ver* | — | `List<TipoResponse>` | 200 |
| POST | `/api/v1/inmuebles/tipos` | admin, super_admin | `TipoRequest` | `TipoResponse` | 201/400/409 |
| PUT | `/api/v1/inmuebles/tipos/{id}` | admin, super_admin | `TipoRequest` | `TipoResponse` | 200/404 |
| GET | `/api/v1/inmuebles` | ver* | `?page&size&estado&tipoId&ciudad&q` | `Page<InmuebleResponse>` | 200 |
| GET | `/api/v1/inmuebles/{id}` | ver* | — | `InmuebleDetalleResponse` | 200/404 |
| POST | `/api/v1/inmuebles` | admin, super_admin, agente_inmuebles | `InmuebleRequest` | `InmuebleResponse` | 201/400/409 |
| PUT | `/api/v1/inmuebles/{id}` | admin, super_admin, agente_inmuebles | `InmuebleRequest` | `InmuebleResponse` | 200/400/404 |
| DELETE | `/api/v1/inmuebles/{id}` | admin, super_admin | — (baja) | — | 204/404/409 |
| PATCH | `/api/v1/inmuebles/{id}/estado` | admin, super_admin, agente_inmuebles | `EstadoRequest{estado}` | `InmuebleResponse` | 200/404 |
| GET | `/api/v1/inmuebles/{id}/imagenes` | ver* | — | `List<ImagenResponse>` | 200 |
| POST | `/api/v1/inmuebles/{id}/imagenes` | admin, super_admin, agente_inmuebles | `ImagenRequest` | `ImagenResponse` | 201 |
| GET | `/api/v1/inmuebles/{id}/caracteristicas` | ver* | — | `List<CaracteristicaResponse>` | 200 |
| POST | `/api/v1/inmuebles/{id}/caracteristicas` | admin, super_admin, agente_inmuebles | `CaracteristicaRequest` | `CaracteristicaResponse` | 201 |
| DELETE | `/api/v1/inmuebles/caracteristicas/{id}` | admin, super_admin, agente_inmuebles | — | — | 204/404 |

> *ver = `admin, super_admin, agente_inmuebles, supervisor` (roles con `inmuebles:ver`).

- **Validaciones:** nombre/direccion/ciudad `@NotBlank`; tipoId `@NotNull`; precioMes `@NotNull @Positive`;
  habitaciones/banos/parqueos `@PositiveOrZero`; nombre de tipo único → 409.
- **Errores:** formato `{status,error,timestamp}` (GlobalExceptionMapper + BusinessException, patrón establecido).

## 5. Reglas de negocio

1. **Tipo válido:** `tipoId` debe existir; nombre de tipo único → 409. No se borra un tipo con inmuebles
   asociados (se desactiva).
2. **Precio:** `precio_mes` obligatorio y positivo. `meses_deposito ≥ 0`; `deposito_garantia ≥ 0`.
3. **Baja lógica:** DELETE ⇒ `estado='baja'`, `activo=false` (no borra). **No** se da de baja si está
   `arrendado` → 409.
4. **Cambio de estado (`PATCH .../estado`):** lo usará M07 para marcar `arrendado` al crear un
   arrendamiento y `disponible` al cerrarlo. Transiciones válidas; no se permite poner `baja` desde aquí
   (eso es DELETE).
5. **Imágenes:** metadato `url` (+ descripcion/orden). `imagen_principal_url` se setea en el alta/edición.
6. **Características:** lista de amenidades de texto libre (p. ej. "Piscina", "Seguridad 24h"); alta y baja
   individuales desde el detalle.

## 6. Mensajería (RabbitMQ)

No aplica en MVP. (Posible `inmueble.estado.cambiado` hacia notificaciones/auditoría — post-MVP.)

## 7. Frontend (`features/inmuebles`)

- **Rutas (lazy):** `/inmuebles` (lista), `/inmuebles/:id` (detalle), `/inmuebles/tipos` (gestión),
  `authGuard`. Enlace en el shell.
- **Componentes:** `Inmuebles` (tabla: nombre, tipo, ciudad, precio/mes, estado; filtros por
  estado/tipo/ciudad + búsqueda; "Nuevo" gateado `inmuebles:crear`), `InmuebleForm` (alta/edición con
  select de tipo + atributos + imagen principal con preview), `InmuebleDetalle` (datos + imágenes +
  características con agregar/quitar), `Tipos`/`TipoForm` (admin).
- **Estado NgRx `inmuebles`** + servicios HTTP. Permisos con `*appHasPermiso` (`inmuebles:*`); errores por snackbar.
- **Edición:** el form se pre-carga con el **detalle completo** (`GET /{id}`), nunca con el resumen de la
  lista (lección de M04: evita borrar campos en el PUT).

## 8. Plan de pruebas

**Backend (`@QuarkusTest` + `@TestSecurity`):**
1. `GET /inmuebles/tipos` → 200 con los 6 seeds.
2. `POST /inmuebles` válido (con tipo seed) → 201; inválido → 400; sin permiso → 403; nombre de tipo duplicado → 409.
3. `GET /inmuebles` (paginado + filtros estado/tipo/ciudad/q).
4. `PATCH .../estado` cambia estado → 200; `DELETE` → `baja`; no baja si `arrendado` → 409.
5. Imágenes: `POST`/`GET`. Características: `POST`/`GET`/`DELETE`.
6. `401` sin token.

**Frontend (vitest):** `InmueblesService` (HTTP), `Inmuebles` (MockStore: render + filtro), gating de "Nuevo".

**Smoke E2E (UI → API → DB):** login `admin.demo` → `/inmuebles` → crear inmueble `[DEMO]` con tipo →
aparece en lista → detalle → agregar imagen + característica → `PATCH /estado` a `arrendado` y de vuelta
a `disponible`; verificar en `db_inmuebles`. 403 por rol; 401 sin token.

**Conteo acumulado esperado:** 88 actuales (55 backend + 33 front) → +~10 backend +~5 front → **suite ≈ 103** (se ajustará).

## 9. Definition of Done del módulo

### Backend
- [ ] Estructura `com.rental.inmuebles`; entidades + enum (`VARCHAR`/`@Enumerated`); Flyway `V1` (4 tablas, índices, 6 tipos seed).
- [ ] Repositorios; `InmuebleService` + `TipoInmuebleService` con reglas §5.
- [ ] `InmuebleResource` `/api/v1/inmuebles...` con `@RolesAllowed`, OpenAPI, paginación + filtros.
- [ ] DTOs validados + responses; `InmuebleMapper`; errores + `PageResponse`.
- [ ] `application.properties` (8085, `db_inmuebles`, OIDC), `Dockerfile`, compose + Traefik.
- [ ] `mvn test` verde; levanta en Docker (perfil prod).

### Frontend
- [ ] `features/inmuebles` (lista + form + detalle con imágenes/características + tipos), rutas lazy + guard, enlace en shell.
- [ ] `InmueblesService` + slice NgRx; permisos con `*appHasPermiso`.
- [ ] `ng build` + `ng lint` limpios; tests vitest en verde.

### Integración
- [ ] Smoke E2E (crear inmueble → imagen/característica → cambio de estado), persistido en `db_inmuebles`.
- [ ] Spec refleja lo construido; `tasks.md` (A+B), `PROGRESS.md`, issue #7 y `lessons.md` actualizados.

## 10. Decisiones y preguntas abiertas

**Decisiones propuestas (confirmar en GATE 1):**
1. **Tipos de inmueble = catálogo simple** (nombre/descr/activo), **sin precios**; el precio es por
   inmueble (`precio_mes`, `deposito_garantia`, `meses_deposito`). (Difiere de M04, donde la categoría
   llevaba la tarifa.)
2. **Mantenimientos e inspecciones de inmueble se difieren** (a M07/operación o post-MVP); M06 = catálogo.
3. **`PATCH /inmuebles/{id}/estado`** incluido ahora (lo consumirá M07).
4. **Imágenes = metadato `url`** (upload a MinIO post-MVP); **características** como lista de texto libre.
5. **Sin REST client a ms-auth** (el esquema de inmuebles no tiene `creado_por`); enums VARCHAR; baja lógica.

**Preguntas abiertas (para GATE 1):**
- **A)** ¿Confirmas **diferir mantenimientos/inspecciones de inmueble** y mantener M06 como catálogo puro,
  o prefieres incluir `mantenimientos_inmueble` ahora (como en M04)?
- **B)** ¿Características como **texto libre** (flexible) o como **lista cerrada** de amenidades predefinidas?
- **C)** ¿Algún filtro adicional en la lista además de estado/tipo/ciudad/búsqueda (p. ej. rango de precio,
  nº de habitaciones)?
