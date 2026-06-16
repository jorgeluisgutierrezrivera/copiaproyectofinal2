# Database Specification — Sistema de Alquiler de Vehículos e Inmuebles

## Stack

- **Motor:** PostgreSQL 15+
- **Autenticación:** Keycloak (OpenID Connect). Este sistema NO almacena contraseñas. El campo `usuarios.keycloak_sub` contiene el claim `sub` del JWT emitido por Keycloak.
- **Arquitectura:** Microservicios. Cada módulo puede vivir en su propia base de datos. El SQL está diseñado para ejecutarse completo en desarrollo y dividirse por servicio en producción.

---

## Resumen de tablas (27 en total)

### Núcleo compartido

| Tabla | Módulo |
|---|---|
| `roles` | Auth |
| `permisos` | Auth |
| `roles_permisos` | Auth |
| `usuarios` | Auth |
| `sesiones_usuario` | Auth |
| `clientes` | Clientes |
| `documentos_cliente` | Clientes |
| `historial_estado_cliente` | Clientes |
| `pagos` | Pagos |
| `recibos` | Pagos |
| `notificaciones` | Notificaciones |
| `auditoria` | Auditoría |
| `configuracion` | Sistema |

### Dominio vehículos

| Tabla | Módulo |
|---|---|
| `categorias_vehiculo` | Vehículos |
| `vehiculos` | Vehículos |
| `imagenes_vehiculo` | Vehículos |
| `alquileres_vehiculo` | Alquileres |
| `contratos_vehiculo` | Alquileres |
| `cargos_adicionales_vehiculo` | Alquileres |
| `mantenimientos_vehiculo` | Vehículos |

### Dominio inmuebles

| Tabla | Módulo |
|---|---|
| `tipos_inmueble` | Inmuebles |
| `inmuebles` | Inmuebles |
| `imagenes_inmueble` | Inmuebles |
| `caracteristicas_inmueble` | Inmuebles |
| `arrendamientos` | Arrendamientos |
| `contratos_arrendamiento` | Arrendamientos |
| `cuotas_arrendamiento` | Arrendamientos |
| `cargos_adicionales_inmueble` | Arrendamientos |
| `inspecciones_inmueble` | Arrendamientos |
| `mantenimientos_inmueble` | Inmuebles |

---

## Decisiones de diseño

- **UUIDs como PK** en todas las tablas — compatible con arquitectura distribuida y sin colisiones entre servicios.
- **`pagos.referencia_id` + `pagos.tipo_origen`** en lugar de dos FK separadas — el microservicio de pagos es agnóstico al dominio.
- **`fotos_url TEXT[]`** en `inspecciones_inmueble` — array nativo de PostgreSQL evita tabla de unión para algo simple.
- **`keycloak_sub`** indexado — es el campo que el backend consulta en cada request autenticado para resolver rol y permisos locales.
- **`configuracion`** como tabla clave-valor — parámetros de negocio (mora, prefijos, moneda) sin tocar código.
- **`auditoria` con JSONB** — snapshots completos antes/después de cada mutación, ideal para trazabilidad regulatoria.
- **Constraints de integridad**: `ck_fechas_v`, `ck_km`, `ck_fechas_i`, `ck_dia_cobro`, `ck_monto_positivo` — validaciones a nivel de base de datos que no dependen del ORM.

---

## ENUMs definidos

```sql
-- Usuarios / Auth
estado_usuario:    activo | inactivo | suspendido
tipo_documento:    ci | pasaporte | ruc | otro
estado_cliente:    activo | inactivo | lista_negra

-- Vehículos
estado_vehiculo:   disponible | en_alquiler | en_mantenimiento | baja
tipo_mantenimiento: preventivo | correctivo | revision
estado_alquiler_v: reservado | activo | completado | cancelado | en_mora

-- Inmuebles
estado_inmueble:   disponible | arrendado | en_mantenimiento | baja
tipo_inspeccion:   entrada | salida | rutina
estado_arrend:     activo | finalizado | cancelado | en_mora
estado_cuota:      pendiente | pagada | en_mora | condonada

-- Pagos / Notificaciones
metodo_pago:       efectivo | transferencia | tarjeta | qr | otro
tipo_pago:         anticipo | saldo | deposito | cuota | cargo_extra | devolucion
estado_pago:       pendiente | procesado | fallido | reembolsado
tipo_origen_pago:  alquiler_vehiculo | arrendamiento_inmueble
canal_notif:       email | sms | in_app | whatsapp
estado_notif:      pendiente | enviado | fallido
```

---

## Schema SQL completo

```sql
-- ============================================================
--  SISTEMA DE ALQUILER DE VEHÍCULOS E INMUEBLES
--  Base de datos completa - PostgreSQL 15+
--  Autenticación: Keycloak (keycloak_sub sincroniza con IDP)
-- ============================================================

-- EXTENSIONES
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- TIPOS ENUM
-- ============================================================

CREATE TYPE estado_usuario     AS ENUM ('activo', 'inactivo', 'suspendido');
CREATE TYPE tipo_documento     AS ENUM ('ci', 'pasaporte', 'ruc', 'otro');
CREATE TYPE estado_cliente     AS ENUM ('activo', 'inactivo', 'lista_negra');
CREATE TYPE estado_vehiculo    AS ENUM ('disponible', 'en_alquiler', 'en_mantenimiento', 'baja');
CREATE TYPE tipo_mantenimiento AS ENUM ('preventivo', 'correctivo', 'revision');
CREATE TYPE estado_alquiler_v  AS ENUM ('reservado', 'activo', 'completado', 'cancelado', 'en_mora');
CREATE TYPE estado_inmueble    AS ENUM ('disponible', 'arrendado', 'en_mantenimiento', 'baja');
CREATE TYPE tipo_inspeccion    AS ENUM ('entrada', 'salida', 'rutina');
CREATE TYPE estado_arrend      AS ENUM ('activo', 'finalizado', 'cancelado', 'en_mora');
CREATE TYPE estado_cuota       AS ENUM ('pendiente', 'pagada', 'en_mora', 'condonada');
CREATE TYPE metodo_pago        AS ENUM ('efectivo', 'transferencia', 'tarjeta', 'qr', 'otro');
CREATE TYPE tipo_pago          AS ENUM ('anticipo', 'saldo', 'deposito', 'cuota', 'cargo_extra', 'devolucion');
CREATE TYPE estado_pago        AS ENUM ('pendiente', 'procesado', 'fallido', 'reembolsado');
CREATE TYPE tipo_origen_pago   AS ENUM ('alquiler_vehiculo', 'arrendamiento_inmueble');
CREATE TYPE canal_notif        AS ENUM ('email', 'sms', 'in_app', 'whatsapp');
CREATE TYPE estado_notif       AS ENUM ('pendiente', 'enviado', 'fallido');

-- ============================================================
-- MÓDULO 1: ROLES Y PERMISOS
-- ============================================================

CREATE TABLE roles (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre      VARCHAR(60)  NOT NULL UNIQUE,
    descripcion TEXT,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE permisos (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    modulo      VARCHAR(60)  NOT NULL,
    accion      VARCHAR(60)  NOT NULL,
    descripcion TEXT,
    UNIQUE (modulo, accion)
);

CREATE TABLE roles_permisos (
    rol_id     UUID NOT NULL REFERENCES roles(id)    ON DELETE CASCADE,
    permiso_id UUID NOT NULL REFERENCES permisos(id) ON DELETE CASCADE,
    PRIMARY KEY (rol_id, permiso_id)
);

-- ============================================================
-- MÓDULO 2: USUARIOS (administradores / agentes)
--  Autenticación delegada a Keycloak.
--  keycloak_sub = campo "sub" del JWT emitido por Keycloak.
--  No se almacena password en este sistema.
-- ============================================================

CREATE TABLE usuarios (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    rol_id          UUID         NOT NULL REFERENCES roles(id),
    keycloak_sub    VARCHAR(255) NOT NULL UNIQUE,
    nombre          VARCHAR(100) NOT NULL,
    apellido        VARCHAR(100) NOT NULL,
    email           VARCHAR(254) NOT NULL UNIQUE,
    telefono        VARCHAR(20),
    foto_url        TEXT,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    ultimo_acceso   TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_usuarios_keycloak ON usuarios(keycloak_sub);
CREATE INDEX idx_usuarios_email    ON usuarios(email);
CREATE INDEX idx_usuarios_rol      ON usuarios(rol_id);

-- Auditoría de sesiones (quién accedió, desde dónde)
CREATE TABLE sesiones_usuario (
    id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id   UUID        NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    ip_address   INET,
    user_agent   TEXT,
    iniciada_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    cerrada_at   TIMESTAMPTZ,
    activa       BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_sesiones_usuario ON sesiones_usuario(usuario_id);

-- ============================================================
-- MÓDULO 3: CLIENTES
-- ============================================================

CREATE TABLE clientes (
    id                 UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre             VARCHAR(100)   NOT NULL,
    apellido           VARCHAR(100)   NOT NULL,
    email              VARCHAR(254)   UNIQUE,
    telefono           VARCHAR(20),
    celular            VARCHAR(20),
    nro_documento      VARCHAR(30)    NOT NULL UNIQUE,
    tipo_documento     tipo_documento NOT NULL DEFAULT 'ci',
    fecha_nacimiento   DATE,
    direccion          TEXT,
    ciudad             VARCHAR(100),
    departamento       VARCHAR(100),
    pais               VARCHAR(100)   NOT NULL DEFAULT 'Bolivia',
    referencia         TEXT,
    estado             estado_cliente NOT NULL DEFAULT 'activo',
    lista_negra        BOOLEAN        NOT NULL DEFAULT FALSE,
    motivo_lista_negra TEXT,
    notas_internas     TEXT,
    creado_por         UUID           REFERENCES usuarios(id),
    created_at         TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_clientes_documento  ON clientes(nro_documento);
CREATE INDEX idx_clientes_email      ON clientes(email);
CREATE INDEX idx_clientes_estado     ON clientes(estado);
CREATE INDEX idx_clientes_nombre     ON clientes(apellido, nombre);

-- Documentos adjuntos del cliente
CREATE TABLE documentos_cliente (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id        UUID           NOT NULL REFERENCES clientes(id) ON DELETE CASCADE,
    tipo_doc          tipo_documento NOT NULL,
    descripcion       VARCHAR(120),
    archivo_url       TEXT           NOT NULL,
    fecha_emision     DATE,
    fecha_vencimiento DATE,
    verificado        BOOLEAN        NOT NULL DEFAULT FALSE,
    verificado_por    UUID           REFERENCES usuarios(id),
    verificado_at     TIMESTAMPTZ,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_docs_cliente ON documentos_cliente(cliente_id);

-- Historial de cambios de estado del cliente
CREATE TABLE historial_estado_cliente (
    id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id   UUID           NOT NULL REFERENCES clientes(id) ON DELETE CASCADE,
    estado_ant   estado_cliente,
    estado_nuevo estado_cliente NOT NULL,
    motivo       TEXT,
    cambiado_por UUID           REFERENCES usuarios(id),
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- ============================================================
-- MÓDULO 4: VEHÍCULOS
-- ============================================================

CREATE TABLE categorias_vehiculo (
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre           VARCHAR(80)    NOT NULL UNIQUE,
    descripcion      TEXT,
    precio_dia       NUMERIC(10,2)  NOT NULL,
    precio_semana    NUMERIC(10,2),
    precio_mes       NUMERIC(10,2),
    deposito         NUMERIC(10,2)  NOT NULL DEFAULT 0,
    km_libre_dia     INT            NOT NULL DEFAULT 200,
    costo_km_extra   NUMERIC(8,2)   NOT NULL DEFAULT 0,
    pasajeros_max    INT            NOT NULL DEFAULT 5,
    activo           BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE vehiculos (
    id                   UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    categoria_id         UUID            NOT NULL REFERENCES categorias_vehiculo(id),
    marca                VARCHAR(60)     NOT NULL,
    modelo               VARCHAR(60)     NOT NULL,
    anio                 SMALLINT        NOT NULL,
    placa                VARCHAR(20)     NOT NULL UNIQUE,
    color                VARCHAR(40),
    nro_chasis           VARCHAR(60)     UNIQUE,
    nro_motor            VARCHAR(60),
    tipo_combustible     VARCHAR(30),
    capacidad_tanque     NUMERIC(6,2),
    kilometraje_actual   INT             NOT NULL DEFAULT 0,
    estado               estado_vehiculo NOT NULL DEFAULT 'disponible',
    imagen_principal_url TEXT,
    ubicacion_actual     VARCHAR(200),
    notas                TEXT,
    activo               BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_vehiculos_estado    ON vehiculos(estado);
CREATE INDEX idx_vehiculos_categoria ON vehiculos(categoria_id);
CREATE INDEX idx_vehiculos_placa     ON vehiculos(placa);

CREATE TABLE imagenes_vehiculo (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    vehiculo_id UUID        NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    url         TEXT        NOT NULL,
    descripcion VARCHAR(120),
    orden       SMALLINT    NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Alquileres de vehículo
CREATE TABLE alquileres_vehiculo (
    id                  UUID              PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id          UUID              NOT NULL REFERENCES clientes(id),
    vehiculo_id         UUID              NOT NULL REFERENCES vehiculos(id),
    usuario_id          UUID              NOT NULL REFERENCES usuarios(id),
    fecha_inicio        DATE              NOT NULL,
    fecha_fin_prevista  DATE              NOT NULL,
    fecha_fin_real      DATE,
    precio_dia          NUMERIC(10,2)     NOT NULL,
    deposito_cobrado    NUMERIC(10,2)     NOT NULL DEFAULT 0,
    total_estimado      NUMERIC(12,2),
    total_final         NUMERIC(12,2),
    km_salida           INT               NOT NULL DEFAULT 0,
    km_retorno          INT,
    combustible_salida  NUMERIC(4,2),
    combustible_retorno NUMERIC(4,2),
    estado              estado_alquiler_v NOT NULL DEFAULT 'reservado',
    lugar_entrega       VARCHAR(200),
    lugar_devolucion    VARCHAR(200),
    observaciones       TEXT,
    created_at          TIMESTAMPTZ       NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ       NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_fechas_v CHECK (fecha_fin_prevista >= fecha_inicio),
    CONSTRAINT ck_km       CHECK (km_retorno IS NULL OR km_retorno >= km_salida)
);

CREATE INDEX idx_alq_v_cliente  ON alquileres_vehiculo(cliente_id);
CREATE INDEX idx_alq_v_vehiculo ON alquileres_vehiculo(vehiculo_id);
CREATE INDEX idx_alq_v_estado   ON alquileres_vehiculo(estado);
CREATE INDEX idx_alq_v_fechas   ON alquileres_vehiculo(fecha_inicio, fecha_fin_prevista);

CREATE TABLE contratos_vehiculo (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    alquiler_id     UUID        NOT NULL UNIQUE REFERENCES alquileres_vehiculo(id),
    nro_contrato    VARCHAR(40) NOT NULL UNIQUE,
    pdf_url         TEXT,
    firmado_cliente BOOLEAN     NOT NULL DEFAULT FALSE,
    firmado_agente  BOOLEAN     NOT NULL DEFAULT FALSE,
    firmado_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE cargos_adicionales_vehiculo (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    alquiler_id    UUID          NOT NULL REFERENCES alquileres_vehiculo(id) ON DELETE CASCADE,
    concepto       VARCHAR(120)  NOT NULL,
    monto          NUMERIC(10,2) NOT NULL,
    motivo         TEXT,
    registrado_por UUID          REFERENCES usuarios(id),
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE mantenimientos_vehiculo (
    id             UUID               PRIMARY KEY DEFAULT uuid_generate_v4(),
    vehiculo_id    UUID               NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    tipo           tipo_mantenimiento NOT NULL,
    descripcion    TEXT               NOT NULL,
    taller         VARCHAR(120),
    fecha_entrada  DATE               NOT NULL,
    fecha_salida   DATE,
    km_entrada     INT,
    costo          NUMERIC(10,2),
    factura_url    TEXT,
    registrado_por UUID               REFERENCES usuarios(id),
    created_at     TIMESTAMPTZ        NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_mant_vehiculo ON mantenimientos_vehiculo(vehiculo_id);

-- ============================================================
-- MÓDULO 5: INMUEBLES
-- ============================================================

CREATE TABLE tipos_inmueble (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre      VARCHAR(80) NOT NULL UNIQUE,
    descripcion TEXT,
    activo      BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE inmuebles (
    id                   UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    tipo_id              UUID            NOT NULL REFERENCES tipos_inmueble(id),
    nombre               VARCHAR(150)    NOT NULL,
    descripcion          TEXT,
    direccion            TEXT            NOT NULL,
    ciudad               VARCHAR(100)    NOT NULL,
    departamento         VARCHAR(100),
    pais                 VARCHAR(100)    NOT NULL DEFAULT 'Bolivia',
    latitud              NUMERIC(10,7),
    longitud             NUMERIC(10,7),
    area_m2              NUMERIC(8,2),
    habitaciones         SMALLINT        NOT NULL DEFAULT 0,
    banos                SMALLINT        NOT NULL DEFAULT 0,
    medios_banos         SMALLINT        NOT NULL DEFAULT 0,
    parqueos             SMALLINT        NOT NULL DEFAULT 0,
    pisos                SMALLINT        NOT NULL DEFAULT 1,
    amoblado             BOOLEAN         NOT NULL DEFAULT FALSE,
    precio_mes           NUMERIC(12,2)   NOT NULL,
    deposito_garantia    NUMERIC(12,2)   NOT NULL DEFAULT 0,
    meses_deposito       SMALLINT        NOT NULL DEFAULT 1,
    estado               estado_inmueble NOT NULL DEFAULT 'disponible',
    imagen_principal_url TEXT,
    notas_internas       TEXT,
    propietario_nombre   VARCHAR(200),
    propietario_contacto VARCHAR(200),
    activo               BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_inmuebles_estado ON inmuebles(estado);
CREATE INDEX idx_inmuebles_tipo   ON inmuebles(tipo_id);
CREATE INDEX idx_inmuebles_ciudad ON inmuebles(ciudad);

CREATE TABLE imagenes_inmueble (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    inmueble_id UUID        NOT NULL REFERENCES inmuebles(id) ON DELETE CASCADE,
    url         TEXT        NOT NULL,
    descripcion VARCHAR(120),
    orden       SMALLINT    NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE caracteristicas_inmueble (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    inmueble_id    UUID         NOT NULL REFERENCES inmuebles(id) ON DELETE CASCADE,
    caracteristica VARCHAR(100) NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Arrendamientos
CREATE TABLE arrendamientos (
    id               UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id       UUID          NOT NULL REFERENCES clientes(id),
    inmueble_id      UUID          NOT NULL REFERENCES inmuebles(id),
    usuario_id       UUID          NOT NULL REFERENCES usuarios(id),
    fecha_inicio     DATE          NOT NULL,
    fecha_fin        DATE          NOT NULL,
    canon_mensual    NUMERIC(12,2) NOT NULL,
    deposito_pagado  NUMERIC(12,2) NOT NULL DEFAULT 0,
    dia_cobro        SMALLINT      NOT NULL DEFAULT 1,
    incremento_anual NUMERIC(5,2)  NOT NULL DEFAULT 0,
    estado           estado_arrend NOT NULL DEFAULT 'activo',
    motivo_fin       TEXT,
    observaciones    TEXT,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_fechas_i  CHECK (fecha_fin > fecha_inicio),
    CONSTRAINT ck_dia_cobro CHECK (dia_cobro BETWEEN 1 AND 28)
);

CREATE INDEX idx_arrend_cliente  ON arrendamientos(cliente_id);
CREATE INDEX idx_arrend_inmueble ON arrendamientos(inmueble_id);
CREATE INDEX idx_arrend_estado   ON arrendamientos(estado);

CREATE TABLE contratos_arrendamiento (
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    arrendamiento_id UUID        NOT NULL UNIQUE REFERENCES arrendamientos(id),
    nro_contrato     VARCHAR(40) NOT NULL UNIQUE,
    pdf_url          TEXT,
    firmado_cliente  BOOLEAN     NOT NULL DEFAULT FALSE,
    firmado_agente   BOOLEAN     NOT NULL DEFAULT FALSE,
    firmado_at       TIMESTAMPTZ,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE cuotas_arrendamiento (
    id               UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    arrendamiento_id UUID          NOT NULL REFERENCES arrendamientos(id) ON DELETE CASCADE,
    mes              SMALLINT      NOT NULL,
    anio             SMALLINT      NOT NULL,
    fecha_vencimiento DATE         NOT NULL,
    monto            NUMERIC(12,2) NOT NULL,
    monto_mora       NUMERIC(10,2) NOT NULL DEFAULT 0,
    dias_mora        INT           NOT NULL DEFAULT 0,
    estado           estado_cuota  NOT NULL DEFAULT 'pendiente',
    pagada_at        TIMESTAMPTZ,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    UNIQUE (arrendamiento_id, mes, anio)
);

CREATE INDEX idx_cuotas_arrend ON cuotas_arrendamiento(arrendamiento_id);
CREATE INDEX idx_cuotas_estado ON cuotas_arrendamiento(estado);
CREATE INDEX idx_cuotas_venc   ON cuotas_arrendamiento(fecha_vencimiento);

CREATE TABLE cargos_adicionales_inmueble (
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    arrendamiento_id UUID          NOT NULL REFERENCES arrendamientos(id) ON DELETE CASCADE,
    concepto         VARCHAR(120)  NOT NULL,
    monto            NUMERIC(10,2) NOT NULL,
    motivo           TEXT,
    registrado_por   UUID          REFERENCES usuarios(id),
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE inspecciones_inmueble (
    id               UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    arrendamiento_id UUID            NOT NULL REFERENCES arrendamientos(id) ON DELETE CASCADE,
    tipo             tipo_inspeccion NOT NULL,
    fecha            DATE            NOT NULL,
    descripcion      TEXT,
    condicion_general VARCHAR(30),
    fotos_url        TEXT[],
    observaciones    TEXT,
    realizado_por    UUID            REFERENCES usuarios(id),
    created_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE TABLE mantenimientos_inmueble (
    id              UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    inmueble_id     UUID          NOT NULL REFERENCES inmuebles(id) ON DELETE CASCADE,
    descripcion     TEXT          NOT NULL,
    tipo            VARCHAR(60),
    fecha_solicitud DATE          NOT NULL,
    fecha_ejecucion DATE,
    proveedor       VARCHAR(120),
    costo           NUMERIC(10,2),
    factura_url     TEXT,
    registrado_por  UUID          REFERENCES usuarios(id),
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- ============================================================
-- MÓDULO 6: PAGOS (genérico para ambos dominios)
-- ============================================================

CREATE TABLE pagos (
    id                 UUID             PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id         UUID             NOT NULL REFERENCES clientes(id),
    tipo_origen        tipo_origen_pago NOT NULL,
    referencia_id      UUID             NOT NULL,
    tipo_pago          tipo_pago        NOT NULL,
    metodo_pago        metodo_pago      NOT NULL,
    monto              NUMERIC(12,2)    NOT NULL,
    estado             estado_pago      NOT NULL DEFAULT 'pendiente',
    referencia_externa VARCHAR(120),
    notas              TEXT,
    registrado_por     UUID             REFERENCES usuarios(id),
    pagado_at          TIMESTAMPTZ,
    created_at         TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_monto_positivo CHECK (monto > 0)
);

CREATE INDEX idx_pagos_cliente  ON pagos(cliente_id);
CREATE INDEX idx_pagos_origen   ON pagos(tipo_origen, referencia_id);
CREATE INDEX idx_pagos_estado   ON pagos(estado);
CREATE INDEX idx_pagos_fecha    ON pagos(pagado_at);

CREATE TABLE recibos (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pago_id     UUID        NOT NULL UNIQUE REFERENCES pagos(id),
    nro_recibo  VARCHAR(40) NOT NULL UNIQUE,
    pdf_url     TEXT,
    emitido_por UUID        REFERENCES usuarios(id),
    emitido_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================================================
-- MÓDULO 7: NOTIFICACIONES
-- ============================================================

CREATE TABLE notificaciones (
    id            UUID             PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id    UUID             NOT NULL REFERENCES clientes(id),
    canal         canal_notif      NOT NULL,
    tipo_origen   tipo_origen_pago,
    referencia_id UUID,
    asunto        VARCHAR(200),
    mensaje       TEXT             NOT NULL,
    estado        estado_notif     NOT NULL DEFAULT 'pendiente',
    intentos      SMALLINT         NOT NULL DEFAULT 0,
    enviado_at    TIMESTAMPTZ,
    error_detalle TEXT,
    created_at    TIMESTAMPTZ      NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notif_cliente ON notificaciones(cliente_id);
CREATE INDEX idx_notif_estado  ON notificaciones(estado);

-- ============================================================
-- MÓDULO 8: AUDITORÍA GENERAL
-- ============================================================

CREATE TABLE auditoria (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id  UUID        REFERENCES usuarios(id),
    tabla       VARCHAR(80) NOT NULL,
    registro_id UUID        NOT NULL,
    accion      VARCHAR(20) NOT NULL,
    datos_ant   JSONB,
    datos_nuevo JSONB,
    ip_address  INET,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_auditoria_tabla   ON auditoria(tabla, registro_id);
CREATE INDEX idx_auditoria_usuario ON auditoria(usuario_id);
CREATE INDEX idx_auditoria_fecha   ON auditoria(created_at);

-- ============================================================
-- MÓDULO 9: CONFIGURACIÓN DEL SISTEMA
-- ============================================================

CREATE TABLE configuracion (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    clave       VARCHAR(80) NOT NULL UNIQUE,
    valor       TEXT        NOT NULL,
    descripcion TEXT,
    updated_by  UUID        REFERENCES usuarios(id),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================================================
-- DATOS SEMILLA
-- ============================================================

INSERT INTO roles (nombre, descripcion) VALUES
    ('super_admin',       'Acceso total al sistema'),
    ('admin',             'Administrador general'),
    ('agente_vehiculos',  'Gestión de alquiler de vehículos'),
    ('agente_inmuebles',  'Gestión de arrendamientos'),
    ('agente_cobranzas',  'Gestión de pagos y mora'),
    ('supervisor',        'Supervisión y reportes');

INSERT INTO permisos (modulo, accion, descripcion) VALUES
    ('clientes',     'ver',      'Ver lista y detalle de clientes'),
    ('clientes',     'crear',    'Registrar nuevos clientes'),
    ('clientes',     'editar',   'Modificar datos de clientes'),
    ('clientes',     'eliminar', 'Desactivar clientes'),
    ('vehiculos',    'ver',      'Ver vehículos'),
    ('vehiculos',    'crear',    'Registrar vehículos'),
    ('vehiculos',    'editar',   'Modificar vehículos'),
    ('vehiculos',    'eliminar', 'Dar de baja vehículos'),
    ('alquileres_v', 'ver',      'Ver alquileres de vehículo'),
    ('alquileres_v', 'crear',    'Crear alquileres de vehículo'),
    ('alquileres_v', 'editar',   'Modificar alquileres de vehículo'),
    ('alquileres_v', 'cerrar',   'Cerrar y finalizar alquileres'),
    ('inmuebles',    'ver',      'Ver inmuebles'),
    ('inmuebles',    'crear',    'Registrar inmuebles'),
    ('inmuebles',    'editar',   'Modificar inmuebles'),
    ('inmuebles',    'eliminar', 'Dar de baja inmuebles'),
    ('arrend',       'ver',      'Ver arrendamientos'),
    ('arrend',       'crear',    'Crear arrendamientos'),
    ('arrend',       'editar',   'Modificar arrendamientos'),
    ('arrend',       'cerrar',   'Finalizar arrendamientos'),
    ('pagos',        'ver',      'Ver registros de pago'),
    ('pagos',        'crear',    'Registrar pagos'),
    ('pagos',        'anular',   'Anular pagos'),
    ('reportes',     'ver',      'Ver reportes y dashboard'),
    ('configuracion','editar',   'Editar configuración del sistema');

INSERT INTO tipos_inmueble (nombre, descripcion) VALUES
    ('Casa',           'Vivienda unifamiliar'),
    ('Apartamento',    'Unidad dentro de edificio'),
    ('Local comercial','Espacio para negocio'),
    ('Oficina',        'Espacio de trabajo profesional'),
    ('Bodega',         'Almacén o depósito'),
    ('Terreno',        'Predio sin construcción');

INSERT INTO categorias_vehiculo (nombre, precio_dia, deposito, km_libre_dia, costo_km_extra, pasajeros_max) VALUES
    ('Económico',    35.00,   200.00, 200, 0.15,  5),
    ('Sedán',        50.00,   300.00, 250, 0.18,  5),
    ('SUV',          80.00,   500.00, 300, 0.22,  7),
    ('Pickup',       90.00,   600.00, 350, 0.25,  5),
    ('Van / Minibus',110.00,  700.00, 400, 0.30, 15),
    ('Lujo',         150.00, 1000.00, 200, 0.35,  5);

INSERT INTO configuracion (clave, valor, descripcion) VALUES
    ('moneda',             'BOB',                  'Moneda base del sistema'),
    ('tasa_mora_diaria',   '0.5',                  '% mora diaria sobre cuota vencida'),
    ('dias_gracia_mora',   '3',                    'Días de gracia antes de aplicar mora'),
    ('prefijo_contrato_v', 'ALQ',                  'Prefijo contratos de vehículo'),
    ('prefijo_contrato_i', 'ARR',                  'Prefijo contratos de inmueble'),
    ('prefijo_recibo',     'REC',                  'Prefijo para recibos de pago'),
    ('email_remitente',    'sistema@empresa.com',  'Email para notificaciones'),
    ('nombre_empresa',     'Empresa de Alquileres','Nombre del negocio'),
    ('keycloak_realm',     'alquileres',           'Realm de Keycloak');
```

---

## Relaciones clave

```
roles              1──N  usuarios
roles              N──N  permisos           (via roles_permisos)
usuarios           1──N  sesiones_usuario
usuarios           1──N  clientes           (creado_por)
clientes           1──N  documentos_cliente
clientes           1──N  historial_estado_cliente
clientes           1──N  alquileres_vehiculo
clientes           1──N  arrendamientos
clientes           1──N  pagos
clientes           1──N  notificaciones
categorias_vehiculo 1──N vehiculos
vehiculos          1──N  imagenes_vehiculo
vehiculos          1──N  alquileres_vehiculo
vehiculos          1──N  mantenimientos_vehiculo
alquileres_vehiculo 1──1 contratos_vehiculo
alquileres_vehiculo 1──N cargos_adicionales_vehiculo
tipos_inmueble     1──N  inmuebles
inmuebles          1──N  imagenes_inmueble
inmuebles          1──N  caracteristicas_inmueble
inmuebles          1──N  arrendamientos
inmuebles          1──N  mantenimientos_inmueble
arrendamientos     1──1  contratos_arrendamiento
arrendamientos     1──N  cuotas_arrendamiento
arrendamientos     1──N  cargos_adicionales_inmueble
arrendamientos     1──N  inspecciones_inmueble
pagos              1──1  recibos
```

---

## División por microservicio (producción)

Cada microservicio gestiona su propio schema o base de datos. Las referencias cruzadas se resuelven vía eventos o llamadas REST, no por FK directas entre bases.

| Microservicio | Tablas propias | Consume de otros |
|---|---|---|
| `ms-auth` | `roles`, `permisos`, `roles_permisos`, `usuarios`, `sesiones_usuario` | — |
| `ms-clientes` | `clientes`, `documentos_cliente`, `historial_estado_cliente` | `usuarios` (via API) |
| `ms-vehiculos` | `categorias_vehiculo`, `vehiculos`, `imagenes_vehiculo`, `mantenimientos_vehiculo` | `usuarios` (via API) |
| `ms-alquileres-v` | `alquileres_vehiculo`, `contratos_vehiculo`, `cargos_adicionales_vehiculo` | `clientes`, `vehiculos`, `usuarios` (via API) |
| `ms-inmuebles` | `tipos_inmueble`, `inmuebles`, `imagenes_inmueble`, `caracteristicas_inmueble`, `mantenimientos_inmueble` | `usuarios` (via API) |
| `ms-arrendamientos` | `arrendamientos`, `contratos_arrendamiento`, `cuotas_arrendamiento`, `cargos_adicionales_inmueble`, `inspecciones_inmueble` | `clientes`, `inmuebles`, `usuarios` (via API) |
| `ms-pagos` | `pagos`, `recibos` | `clientes`, `usuarios` (via API) |
| `ms-notificaciones` | `notificaciones` | eventos del bus |
| `ms-auditoria` | `auditoria` | eventos del bus |
| `ms-config` | `configuracion` | — |

---

## Flujo de autenticación con Keycloak

```
1. Usuario abre Angular 21 → redirige a Keycloak login
2. Keycloak emite JWT con claim "sub" (UUID único del usuario en Keycloak)
3. Angular adjunta el JWT en cada request: Authorization: Bearer <token>
4. API Gateway valida la firma del JWT contra la clave pública del Realm
5. El microservicio extrae "sub" del JWT y consulta:
       SELECT * FROM usuarios WHERE keycloak_sub = $1 AND activo = TRUE
6. Con el usuario resuelto, carga rol y permisos para autorizar la acción
7. Registra la sesión en sesiones_usuario si aplica
```

---

## Notas para Claude Code

- Ejecutar el SQL completo en orden: extensiones → enums → tablas → índices → seeds.
- Los seeds de `roles` y `permisos` deben ejecutarse antes que cualquier `INSERT` en `usuarios`.
- Para tests, usar `TRUNCATE ... RESTART IDENTITY CASCADE` en orden inverso al de creación.
- La columna `fotos_url TEXT[]` en `inspecciones_inmueble` es un array nativo de PostgreSQL. En el ORM mapear como `List<String>` (Java) o `string[]` (TypeScript).
- `pagos.referencia_id` no tiene FK declarada — la validación de que el UUID apunta a un registro válido es responsabilidad del microservicio de pagos en la capa de aplicación.
- Todos los `updated_at` deben actualizarse automáticamente. Crear un trigger o usar la funcionalidad del ORM (`@UpdateTimestamp` en Hibernate, `{ timestamps: true }` en Sequelize, etc.).
