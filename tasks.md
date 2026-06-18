# tasks.md — Seguimiento maestro

> Documento vivo. Regla de oro: **un módulo a la vez, plan antes de implementar, marcar a medida que
> se avanza.** Tres niveles: A (estado general), B (bitácora por módulo cerrado), C (mejoras post-MVP).
> Toda transición toca también `PROGRESS.md` y el GitLab Issue del módulo.

---

## Nivel A — Estado general

- [x] Módulo 00 — Infraestructura  ✅
- [x] Módulo 01 — Config  ✅
- [x] Módulo 02 — Auth  ✅
- [x] Módulo 03 — Clientes  ✅
- [x] Módulo 04 — Vehículos  ✅
- [x] Módulo 05 — Alquileres  ✅
- [x] Módulo 06 — Inmuebles  ✅
- [x] Módulo 07 — Arrendamientos  ✅
- [x] Módulo 08 — Pagos  ✅
- [x] Módulo 09 — Notificaciones  ✅
- [x] Módulo 10 — Auditoría  ✅
- [ ] Módulo 11 — Dashboard  🔍 (construido y verificado — en revisión, GATE 2)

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
  → RESUELTO: JDK 21 (Temurin 21.0.11) instalado + JAVA_HOME; login en navegador verificado por el humano.

### Módulo 01 — Config ✅ (cerrado, commit 938e3ae)
- **Qué:** parámetros de negocio clave-valor (moneda, mora, prefijos, datos de empresa) consultables
  por cualquier servicio autenticado y editables por admin desde la UI. Primer microservicio Quarkus.
- **Cómo:** `ms-config` (entidad `Configuracion`, `ConfiguracionRepository`, `ConfigService`,
  `ConfigResource` `/api/v1/config`, DTOs, `ConfigMapper`, `BusinessException`+`GlobalExceptionMapper`+
  `ValidationExceptionMapper`, `PageResponse`), Flyway `V1__init_config.sql` (tabla + 9 seeds). Feature
  Angular `features/configuracion`: `ConfigService`, slice **NgRx** (`createFeature`+effects), tabla
  Material + diálogo de edición (form reactivo, gateado por rol), ruta lazy + `authGuard`, enlace en shell.
- **Reglas:** clave única e inmutable (PUT no cambia clave); patrón `^[a-z0-9_]+$`; escritura solo
  `admin`/`super_admin` (403 al resto); lectura para cualquier token válido; `updated_at`/`updated_by` en cada escritura.
- **Impacto en esquema/contrato:** crea la tabla `configuracion` en `db_config` (Flyway). Define el
  contrato `/api/v1/config` y el patrón base (Flyway+validate, OIDC, paginación, errores, Dockerfile, Traefik) para los módulos siguientes.
- **Verificado:** **12/12 backend** (`@QuarkusTest`+`@TestSecurity`) + **9/9 front** (vitest) = suite ≈21;
  `ng build`/lint OK. **E2E** vía Traefik con JWT real de `admin.demo`: editar `dias_gracia_mora` 3→5
  persiste en `db_config`; 401 sin token; 403 no-admin. Login en navegador verificado por el humano.
- **Decisiones (GATE 1):** NgRx; UI solo edita (no crea); 403 por `@TestSecurity`. `updated_by` sin FK
  (se reconcilia con `usuarios.id` en M02). Sin DELETE. Sin eventos/REST clients.
- **Correcciones de infra (M00) incluidas:** Postgres host **5433** (choque con PG local 18.4); Traefik
  por **file provider** (provider Docker no conecta en Windows/Engine 29); **issuer Keycloak** fijo
  `localhost:8080` (split-horizon); tests backend contra `db_config_test` (Dev Services no conecta).
- **Pendiente / Siguiente:** caché de parámetros (`@CacheResult`) → posible post-MVP. → Módulo 02 (Auth, `ms-auth`).

### Módulo 02 — Auth ✅ (cerrado, commit 40948dc)
- **Qué:** identidad local del sistema sincronizada con Keycloak. `/me` resuelve o **aprovisiona (JIT)**
  el usuario por `keycloak_sub`, mapea su rol, deriva permisos granulares y registra la sesión. CRUD de
  usuarios y consulta de roles para administración.
- **Cómo:** `ms-auth` (8081, db_auth): entidades `Rol`/`Permiso`/`Usuario`/`SesionUsuario` +
  `@ManyToMany roles_permisos`; `UsuarioService` (JIT, precedencia de rol, permisos, sesión 30 min) y
  `RolService`; `UsuarioResource`/`RolResource` (`/api/v1/auth/...`); Flyway `V1__init_auth.sql`
  (tablas + seeds roles(6)/permisos(25) + matriz). Frontend: slice NgRx `auth` desde `/me`, directiva
  `*appHasPermiso`, `rolGuard`, perfil en el shell, pantalla `features/usuarios` (lista + editar).
- **Reglas:** identidad por `keycloak_sub`; JIT con rol por precedencia (super_admin>…>supervisor, default
  supervisor); permisos `["modulo:accion"]` desde `roles_permisos`; sesión una por ventana de 30 min;
  `keycloak_sub`/email únicos (409); crear solo super_admin; admin no asigna super_admin.
- **Impacto en esquema/contrato:** crea `roles`/`permisos`/`roles_permisos`/`usuarios`/`sesiones_usuario`
  en `db_auth`. Define `/api/v1/auth/*`. Habilita a los módulos siguientes a resolver `usuarios.id` vía REST.
- **Verificado:** **10/10 backend** + **16/16 front** (suite ≈38) + lint OK. **E2E** vía Traefik con JWT
  de `admin.demo`: `/me` aprovisiona (super_admin, 25 permisos), `db_auth` usuarios=1 y sesiones=1, 401 sin token.
- **Decisiones (GATE 1):** JIT; core/auth + pantalla Usuarios; matriz de permisos aprobada.
- **Divergencias:** `ip_address` TEXT (no INET); claims desde `SecurityIdentity` (no `@Inject JsonWebToken`);
  reiniciar Traefik tras editar `dynamic.yml` (Windows).
- **Pendiente / Siguiente:** reconciliar `updated_by` de M01 (guardó el `sub`) cuando otros módulos
  resuelvan `usuarios.id` vía ms-auth. → Módulo 03 (Clientes, `ms-clientes`).

### Módulo 03 — Clientes ✅ (cerrado, commit 85a6e02)
- **Qué:** gestión integral de clientes (personas que alquilan/arriendan): CRUD con búsqueda y filtros,
  documentos adjuntos, historial de cambios de estado y lista negra. Baja lógica.
- **Cómo:** `ms-clientes` (8082, db_clientes): entidades `Cliente`/`DocumentoCliente`/`HistorialEstadoCliente`
  + enums (`VARCHAR`/`@Enumerated`), Flyway `V1__init_clientes.sql`; `ClienteService` (reglas), `ClienteResource`
  `/api/v1/clientes...`; **`MsAuthClient`** (REST reactivo + `AccessTokenRequestReactiveFilter`) resuelve
  `creado_por = usuarios.id`. Frontend `features/clientes`: lista (búsqueda/filtros) + `ClienteForm` +
  `ListaNegraDialog` + `ClienteDetalle` (documentos + historial); slice NgRx; acciones gateadas con `*appHasPermiso`.
- **Reglas:** `nro_documento`/email únicos (409); baja lógica (`estado=inactivo`); historial automático en
  cada cambio de estado; lista negra requiere motivo y fija `estado=lista_negra`.
- **Impacto en esquema/contrato:** crea `clientes`/`documentos_cliente`/`historial_estado_cliente` en
  `db_clientes`. Define `/api/v1/clientes`. **Estrena el patrón inter-servicio** (REST a ms-auth con token propagado).
- **Verificado:** **11/11 backend** + **21/21 front** (suite 54) + lint OK. **E2E** vía Traefik con JWT de
  `admin.demo`: crear cliente → `creado_por` resuelto vía ms-auth; lista negra → `lista_negra` + 2 eventos de
  historial; 401 sin token; persiste en `db_clientes`. Dato `[DEMO]` limpiado.
- **Decisiones (GATE 1):** REST a ms-auth (token propagado); documentos = metadato `archivo_url`; enums VARCHAR.
- **Divergencias:** `@RegisterProvider(AccessTokenRequestReactiveFilter.class)` para propagar token (no `@AccessToken`);
  estado NgRx sin propiedades opcionales.
- **Pendiente / Siguiente:** upload real de documentos a MinIO (post-MVP). → Módulo 04 (Vehículos, `ms-vehiculos`).

### Módulo 04 — Vehículos ✅ (cerrado, commit 3d5ad83)
- **Qué:** gestión de la flota — categorías (tarifas), vehículos, imágenes y mantenimientos, con estado
  operativo (`disponible`/`en_alquiler`/`en_mantenimiento`/`baja`).
- **Cómo:** `ms-vehiculos` (8083, db_vehiculos): entidades `CategoriaVehiculo`/`Vehiculo`/`ImagenVehiculo`/
  `MantenimientoVehiculo` + enums; Flyway `V1` (4 tablas + 6 categorías seed); `CategoriaService` +
  `VehiculoService` (reglas), `VehiculoResource` `/api/v1/vehiculos...`; `MsAuthClient` → `registrado_por`.
  Frontend `features/vehiculos`: lista (filtros estado/categoría/búsqueda) + `VehiculoForm` (con imagen
  principal URL + preview) + `VehiculoDetalle` (imágenes + mantenimientos, abrir/cerrar) + `Categorias`.
- **Reglas:** placa/chasis únicos (409); baja lógica (no si `en_alquiler`); abrir mantenimiento ⇒
  `en_mantenimiento`, cerrar ⇒ `disponible`; `PATCH /estado` (para M05); categoría con `precio_dia` positivo.
- **Impacto en esquema/contrato:** crea `categorias_vehiculo`/`vehiculos`/`imagenes_vehiculo`/
  `mantenimientos_vehiculo` en `db_vehiculos`. Define `/api/v1/vehiculos`; expone `PATCH /estado` que consumirá M05.
- **Verificado:** **11/11 backend** + **26/26 front** (suite 70) + lint OK. **E2E** vía Traefik: crear
  vehículo; mantenimiento abre (`registrado_por` vía ms-auth) → `en_mantenimiento`; cerrar → `disponible`;
  filtros; 401 sin token; persiste en `db_vehiculos`. Dato `[DEMO]` limpiado.
- **Correcciones (GATE 2):** edición carga el detalle completo (fix de pérdida de datos; aplicado también
  a clientes); UI para agregar imágenes y campo de imagen principal con preview en el form.
- **Decisiones (GATE 1):** imágenes metadato URL; mantenimientos con cambio de estado; `PATCH /estado`; enums VARCHAR.
- **Pendiente / Siguiente:** upload real de imágenes a MinIO (post-MVP). → Módulo 05 (Alquileres, `ms-alquileres-v`).

### Módulo 05 — Alquileres de vehículo ✅ (cerrado, MR !7 → commit 9c7767d, tag v0.05-modulo-alquileres-v)
- **Qué:** ciclo de vida del alquiler de vehículos — reserva → entrega → devolución (completar)/cancelación,
  con cargos adicionales (automáticos + manuales) y contrato. Primer módulo transaccional y de mayor integración.
- **Cómo:** `ms-alquileres-v` (8084, db_alquileres_v): entidades `AlquilerVehiculo`/`ContratoVehiculo`/
  `CargoAdicionalVehiculo` + enum `EstadoAlquilerV` (VARCHAR); Flyway `V1` (3 tablas, ck_fechas/ck_km, índices);
  `AlquilerService` (reglas §5); `AlquilerResource` `/api/v1/alquileres-vehiculo...`. REST clients con token
  propagado a `ms-clientes`/`ms-vehiculos`/`ms-auth`/`ms-config`. Frontend `features/alquileres`: lista (filtro
  estado) + `ReservaForm` + `AlquilerDetalle` (entregar/completar/cancelar, cargos, contrato) + diálogos.
- **Reglas:** cliente no en lista negra y vehículo `disponible` (409); sin solape de fechas (409); snapshot de
  tarifa de la categoría; `total_estimado = precio_dia*días`; al completar, cargos automáticos (km excedente +
  combustible faltante) y `total_final = total_estimado + Σ cargos`; transiciones de estado validadas; contrato
  `<prefijo_contrato_v>-<secuencial>` (único, duplicado 409).
- **Impacto en esquema/contrato:** crea 3 tablas en `db_alquileres_v`. Consume `PATCH /vehiculos/{id}/estado`
  (M04) y **añade `PATCH /vehiculos/{id}/kilometraje`** a ms-vehiculos (en esta rama). Sincroniza el vehículo:
  reserva→`en_alquiler`, completar/cancelar→`disponible`; al completar fija `kilometraje_actual = km_retorno`.
- **Verificado (2026-06-17):** **11/11 backend** (+ ms-vehiculos 11/11) + **33/33 front** + lint OK. **E2E 9/9**
  (`infrastructure/smoke-alquileres-v.ps1`): reservar (est. 175) → `en_alquiler` → entregar `activo` → completar
  `completado` (final 1250 con cargos *Km excedente*+*Combustible faltante*) → vehículo `disponible` km=8000;
  contrato `ALQ-00001` + duplicado 409.
- **Decisiones (GATE 1):** cargos automáticos; contratos con prefijo de ms-config; `PATCH /kilometraje` en M04.
- **Pendiente / Siguiente:** PDF de contrato a MinIO (post-MVP). → Módulo 06 (Inmuebles, `ms-inmuebles`).

### Módulo 06 — Inmuebles ✅ (cerrado, MR !8 → commit 00cd572, tag v0.06-modulo-inmuebles)
- **Qué:** catálogo inmobiliario — tipos, inmuebles (atributos físicos + precio mensual + garantía),
  imágenes, características (amenidades) y mantenimientos. Análogo inmobiliario del M04 (Vehículos); habilita M07.
- **Cómo:** `ms-inmuebles` (8085, db_inmuebles): entidades `TipoInmueble`/`Inmueble`/`ImagenInmueble`/
  `CaracteristicaInmueble`/`MantenimientoInmueble` + enum `EstadoInmueble` (VARCHAR); Flyway `V1` (5 tablas,
  índices, 6 tipos seed); `InmuebleService` + `TipoInmuebleService`; `MsAuthClient` (token propagado) para
  `registrado_por`. Frontend `features/inmuebles`: lista (filtros estado/tipo/ciudad/q) + `InmuebleForm` +
  `InmuebleDetalle` (imágenes + características + mantenimientos) + gestión de tipos + diálogos.
- **Reglas:** tipo válido y nombre único (409); `precio_mes` positivo; baja lógica (no si `arrendado` → 409);
  mantenimiento abre `en_mantenimiento`/cierra `disponible`; `PATCH /estado` (para M07); características texto libre.
- **Impacto en esquema/contrato:** crea 5 tablas en `db_inmuebles`. Expone `PATCH /inmuebles/{id}/estado` que
  consumirá M07. Sin FK físicas a otras BD (registrado_por es UUID lógico vía ms-auth).
- **Verificado (2026-06-17):** **12/12 backend** + **39/39 front** + lint OK. **E2E 10/10**
  (`infrastructure/smoke-inmuebles.ps1`): 6 tipos seed, crear (precio 3200), imagen, característica *Piscina*,
  mantenimiento abre→`en_mantenimiento` / cierra→`disponible` (registrado_por vía ms-auth), `PATCH /estado`
  `arrendado`, listado filtrado, baja lógica del `[DEMO]`.
- **Decisiones (GATE 1):** mantenimientos incluidos (como M04, registrado_por vía ms-auth); características
  texto libre; filtros estándar; inspecciones diferidas a M07; tipos sin precio (precio por inmueble).
- **Pendiente / Siguiente:** upload de imágenes/facturas a MinIO + inspecciones (post-MVP/M07). → Módulo 07 (Arrendamientos, `ms-arrendamientos`).

### Módulo 07 — Arrendamientos ✅ (cerrado, MR !9 → commit 6be354c, tag v0.07-modulo-arrendamientos)
- **Qué:** ciclo del arriendo de inmuebles a mediano/largo plazo — crear (con cronograma de cuotas mensuales),
  cobro de cuotas, mora, cargos, contrato e inspecciones de entrada/salida. Paralelo inmobiliario de M05.
- **Cómo:** `ms-arrendamientos` (8086, db_arrendamientos): entidades `Arrendamiento`/`ContratoArrendamiento`/
  `CuotaArrendamiento`/`CargoAdicionalInmueble`/`InspeccionInmueble` + enums (VARCHAR); Flyway `V1` (5 tablas,
  ck_fechas_i/ck_dia_cobro, índices); `ArrendamientoService`; `ArrendamientoResource` `/api/v1/arrendamientos`.
  4 REST clients con token propagado (clientes/inmuebles/auth/config). Frontend `features/arrendamientos`:
  lista (filtro estado) + `ArrendamientoForm` + `ArrendamientoDetalle` (cuotas con pagar, cargos, contrato,
  inspecciones, finalizar/cancelar) + diálogos.
- **Reglas:** cliente no lista negra + inmueble disponible (409); `fecha_fin > fecha_inicio`; snapshot de canon
  desde ms-inmuebles; generación de cuotas mensuales; cobro de cuota (no re-pago, 409); mora *lazy* con config
  (tasa/gracia); contrato `<prefijo_contrato_i>-<secuencial>` (único, 409); transiciones de estado validadas.
- **Impacto en esquema/contrato:** crea 5 tablas en `db_arrendamientos`. Consume `PATCH /inmuebles/{id}/estado`
  (M06): crear→`arrendado`, finalizar/cancelar→`disponible`. Expone cobro de cuota (el ledger de pagos es M08).
- **Verificado (2026-06-17):** **12/12 backend** + **46/46 front** + lint OK. **E2E 10/10**
  (`infrastructure/smoke-arrendamientos.ps1`): crear (canon 800) → `arrendado` → 5 cuotas → pagar 1ª →
  cargo → contrato `ARR-00001` + dup 409 → inspección entrada → finalizar + inmueble `disponible`.
- **Decisiones (GATE 1):** cobro de cuota en M07; mora *lazy* con ms-config; inspecciones incluidas.
- **Pendiente / Siguiente:** ledger de pagos/recibos + mora programada (M08). → Módulo 08 (Pagos, `ms-pagos`).

### Módulo 08 — Pagos ✅ (cerrado, MR !10 → commit da628b5, tag v0.08-modulo-pagos)
- **Qué:** registro centralizado de pagos (anticipo/saldo/depósito/**cuota**/cargo_extra/devolución) con
  método de pago, estado y **recibos** numerados; transversal a alquileres (M05) y arrendamientos (M07).
- **Cómo:** `ms-pagos` (8087, db_pagos): entidades `Pago`/`Recibo` + enums (VARCHAR); Flyway `V1` (2 tablas,
  ck_monto_positivo, índices); `PagoService`; `PagoResource` `/api/v1/pagos`. 4 REST clients con token
  propagado (clientes/auth/config/arrendamientos). Frontend `features/pagos`: lista (filtros estado/origen) +
  `PagoForm` + `PagoDetalle` (anular, emitir/ver recibo).
- **Reglas:** cliente válido (404); monto > 0; pago nace `procesado` (caja); al registrar un pago `tipo_pago=cuota`
  de arrendamiento marca la cuota pagada en M07 (*best-effort*); anular `procesado→reembolsado` (no si tiene
  recibo); recibo `<prefijo_recibo>-<secuencial>` (único por pago, 409); recibo solo de pago procesado.
- **Impacto en esquema/contrato:** crea `pagos`/`recibos` en `db_pagos`. Consume
  `PATCH /arrendamientos/cuotas/{id}/pagar` (M07) — cierra el lazo del cobro de cuotas.
- **Verificado (2026-06-17):** **11/11 backend** + **52/52 front** + lint OK. **E2E 7/7**
  (`infrastructure/smoke-pagos.ps1`): pago de cuota (procesado) → cuota `pagada` en M07 → recibo `REC-00001`
  + dup 409 → anular 2º pago (`reembolsado`) → listar.
- **Decisiones (GATE 1):** marca cuota en M07 (best-effort); `procesado` inmediato; recibos incluidos.
- **Pendiente / Siguiente:** PDF de recibo a MinIO + pasarela real (post-MVP). → Módulo 09 (Notificaciones, `ms-notificaciones`).

### Módulo 09 — Notificaciones ✅ (cerrado, MR !11 → commit be44490, tag v0.09-modulo-notificaciones)
- **Qué:** registro y "envío" (simulado) de avisos a clientes (email/SMS/in-app/WhatsApp) con control de
  estado e intentos; incluye generador de recordatorios de cuotas.
- **Cómo:** `ms-notificaciones` (8088, db_notif): entidad `Notificacion` + enums (VARCHAR); Flyway `V1`
  (1 tabla, índices); `NotificacionService`; `NotificacionResource` `/api/v1/notificaciones`. 3 REST clients
  con token propagado (clientes/config/arrendamientos). Frontend `features/notificaciones`: lista (filtros
  estado/canal) + `NotificacionForm` + `NotificacionDetalle` (enviar/reintentar). Gateo por **rol**.
- **Reglas:** cliente válido (404); registrar → `pendiente`; enviar/reintentar → `enviado` (intentos++);
  reenviar una `enviado` → 409; recordatorios consulta `ms-arrendamientos` y crea un aviso por cuota
  pendiente/en mora. Envío **simulado** (sin proveedor real).
- **Impacto en esquema/contrato:** crea `notificaciones` en `db_notif`. Consume
  `GET /arrendamientos/{id}/cuotas` (M07). **Infra:** cliente Keycloak creado vía API admin (no estaba en
  el realm); gateo por roles (no hay permiso `notificaciones` en el seed).
- **Verificado (2026-06-18):** **10/10 backend** + **58/58 front** + lint OK. **E2E 7/7**
  (`infrastructure/smoke-notificaciones.ps1`): registrar → enviar → reenviar 409 → recordatorios (3) → listar.
- **Decisiones (GATE 1):** API síncrona con envío simulado; recordatorios incluidos; gateo por roles.
- **Pendiente / Siguiente:** proveedor real (SMTP/Twilio) + consumo de eventos RabbitMQ (post-MVP). → Módulo 10 (Auditoría, `ms-auditoria`).

### Módulo 10 — Auditoría ✅ (cerrado, MR !12 → commit 55ff9bd, tag v0.10-modulo-auditoria)
- **Qué:** bitácora central e inmutable (quién/qué/cuándo/sobre qué registro) con `datos_ant`/`datos_nuevo`
  en JSONB; consultas con filtros y línea de tiempo por registro.
- **Cómo:** `ms-auditoria` (8089, db_audit): entidad `Auditoria` con `@JdbcTypeCode(SqlTypes.JSON)` sobre
  `Map`; Flyway `V1` (1 tabla, índices); `AuditoriaService`; `AuditoriaResource` `/api/v1/auditoria`. REST
  client `ms-auth` (actor). Frontend `features/auditoria`: lista con filtros + detalle con diff (solo lectura).
  Gateo por **rol**.
- **Reglas:** alta + lectura (inmutable por contrato); registrar setea actor vía ms-auth; filtros por
  tabla/usuario/acción/registro/rango de fechas; línea de tiempo `/registro/{tabla}/{id}`.
- **Impacto en esquema/contrato:** crea `auditoria` en `db_audit` (`ip_address` VARCHAR en vez de INET).
  **Infra:** cliente Keycloak creado vía API admin; gateo por roles (sin permiso `auditoria` en el seed).
- **Verificado (2026-06-18):** **10/10 backend** + **63/63 front** + lint OK. **E2E 6/6**
  (`infrastructure/smoke-auditoria.ps1`): registrar x2 (JSONB) → listar filtro → línea de tiempo (2) → detalle diff.
- **Decisiones (GATE 1):** API-driven; gateo por roles; línea de tiempo incluida.
- **Pendiente / Siguiente:** auto-auditoría por eventos/interceptor (post-MVP). → Módulo 11 (Dashboard, `ms-dashboard`).

### Módulo 11 — Dashboard 🔍 (construido y verificado — GATE 2 pendiente)
- **Qué:** panel ejecutivo de KPIs que **agrega en vivo** los datos de todos los dominios (flota, inmuebles,
  alquileres, arrendamientos, clientes, pagos). Módulo final.
- **Cómo:** `ms-dashboard` (8091, **sin BD**, stateless): 6 REST clients con token propagado leen
  `totalElements` de los listados (`size=1`); `DashboardService` agrega best-effort; `DashboardResource`
  `GET /api/v1/dashboard/resumen`. Frontend `features/dashboard`: tarjetas de KPI por dominio + barras CSS.
- **Reglas:** agregación en vivo (no persiste); resiliente (servicio caído → KPI 0); gateo por
  `reportes:ver` (roles admin/super_admin/supervisor).
- **Impacto en esquema/contrato:** ninguno (no crea tablas; no hay `db_dashboard`). **Infra:** cliente
  Keycloak creado vía API admin.
- **Verificado (2026-06-18):** **4/4 backend** + **66/66 front** + lint OK. **E2E 5/5**
  (`infrastructure/smoke-dashboard.ps1`): resumen agregado coherente con datos reales.
- **Decisiones (GATE 1):** stateless agregador; tarjetas KPI + barras CSS; nueva pestaña /dashboard.
- **Pendiente / Siguiente:** gráficos avanzados / históricos (post-MVP). **Último módulo del proyecto.**

---

## Nivel C — Mejoras post-MVP

> Trabajo posterior al proyecto base. Cada bloque referencia su plan aprobado en
> `docs/modules/post-mvp/<nombre>.md`, con sub-checklist y cierre.

_(vacío)_
