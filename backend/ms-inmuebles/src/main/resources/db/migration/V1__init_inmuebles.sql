-- Módulo 06 — Inmuebles. Enums como VARCHAR. Sin FK a usuarios (otra BD).
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE tipos_inmueble (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre      VARCHAR(80) NOT NULL UNIQUE,
    descripcion TEXT,
    activo      BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE inmuebles (
    id                   UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tipo_id              UUID          NOT NULL REFERENCES tipos_inmueble(id),
    nombre               VARCHAR(150)  NOT NULL,
    descripcion          TEXT,
    direccion            TEXT          NOT NULL,
    ciudad               VARCHAR(100)  NOT NULL,
    departamento         VARCHAR(100),
    pais                 VARCHAR(100)  NOT NULL DEFAULT 'Bolivia',
    latitud              NUMERIC(10,7),
    longitud             NUMERIC(10,7),
    area_m2              NUMERIC(8,2),
    habitaciones         INT           NOT NULL DEFAULT 0,
    banos                INT           NOT NULL DEFAULT 0,
    medios_banos         INT           NOT NULL DEFAULT 0,
    parqueos             INT           NOT NULL DEFAULT 0,
    pisos                INT           NOT NULL DEFAULT 1,
    amoblado             BOOLEAN       NOT NULL DEFAULT FALSE,
    precio_mes           NUMERIC(12,2) NOT NULL,
    deposito_garantia    NUMERIC(12,2) NOT NULL DEFAULT 0,
    meses_deposito       INT           NOT NULL DEFAULT 1,
    estado               VARCHAR(20)   NOT NULL DEFAULT 'disponible',
    imagen_principal_url TEXT,
    notas_internas       TEXT,
    propietario_nombre   VARCHAR(200),
    propietario_contacto VARCHAR(200),
    activo               BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ   NOT NULL DEFAULT NOW()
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

CREATE INDEX idx_img_inmueble ON imagenes_inmueble(inmueble_id);

CREATE TABLE caracteristicas_inmueble (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    inmueble_id    UUID         NOT NULL REFERENCES inmuebles(id) ON DELETE CASCADE,
    caracteristica VARCHAR(100) NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_caract_inmueble ON caracteristicas_inmueble(inmueble_id);

CREATE TABLE mantenimientos_inmueble (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    inmueble_id     UUID          NOT NULL REFERENCES inmuebles(id) ON DELETE CASCADE,
    descripcion     TEXT          NOT NULL,
    tipo            VARCHAR(60),
    fecha_solicitud DATE          NOT NULL,
    fecha_ejecucion DATE,
    proveedor       VARCHAR(120),
    costo           NUMERIC(10,2),
    factura_url     TEXT,
    registrado_por  UUID,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_mant_inmueble ON mantenimientos_inmueble(inmueble_id);

-- Seeds de tipos de inmueble (schema_full.sql)
INSERT INTO tipos_inmueble (nombre, descripcion) VALUES
    ('Casa',            'Vivienda unifamiliar'),
    ('Apartamento',     'Unidad dentro de edificio'),
    ('Local comercial', 'Espacio para negocio'),
    ('Oficina',         'Espacio de trabajo profesional'),
    ('Bodega',          'Almacén o depósito'),
    ('Terreno',         'Predio sin construcción');
