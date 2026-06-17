-- Módulo 04 — Vehículos. Enums como VARCHAR. Sin FK a usuarios (otra BD).
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE categorias_vehiculo (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre         VARCHAR(80)   NOT NULL UNIQUE,
    descripcion    TEXT,
    precio_dia     NUMERIC(10,2) NOT NULL,
    precio_semana  NUMERIC(10,2),
    precio_mes     NUMERIC(10,2),
    deposito       NUMERIC(10,2) NOT NULL DEFAULT 0,
    km_libre_dia   INT           NOT NULL DEFAULT 200,
    costo_km_extra NUMERIC(8,2)  NOT NULL DEFAULT 0,
    pasajeros_max  INT           NOT NULL DEFAULT 5,
    activo         BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE vehiculos (
    id                   UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    categoria_id         UUID         NOT NULL REFERENCES categorias_vehiculo(id),
    marca                VARCHAR(60)  NOT NULL,
    modelo               VARCHAR(60)  NOT NULL,
    anio                 SMALLINT     NOT NULL,
    placa                VARCHAR(20)  NOT NULL UNIQUE,
    color                VARCHAR(40),
    nro_chasis           VARCHAR(60)  UNIQUE,
    nro_motor            VARCHAR(60),
    tipo_combustible     VARCHAR(30),
    capacidad_tanque     NUMERIC(6,2),
    kilometraje_actual   INT          NOT NULL DEFAULT 0,
    estado               VARCHAR(20)  NOT NULL DEFAULT 'disponible',
    imagen_principal_url TEXT,
    ubicacion_actual     VARCHAR(200),
    notas                TEXT,
    activo               BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW()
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

CREATE INDEX idx_img_vehiculo ON imagenes_vehiculo(vehiculo_id);

CREATE TABLE mantenimientos_vehiculo (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    vehiculo_id    UUID         NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    tipo           VARCHAR(20)  NOT NULL,
    descripcion    TEXT         NOT NULL,
    taller         VARCHAR(120),
    fecha_entrada  DATE         NOT NULL,
    fecha_salida   DATE,
    km_entrada     INT,
    costo          NUMERIC(10,2),
    factura_url    TEXT,
    registrado_por UUID,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_mant_vehiculo ON mantenimientos_vehiculo(vehiculo_id);

-- Seeds de categorías (schema_full.sql)
INSERT INTO categorias_vehiculo (nombre, precio_dia, deposito, km_libre_dia, costo_km_extra, pasajeros_max) VALUES
    ('Económico',     35.00,  200.00, 200, 0.15,  5),
    ('Sedán',         50.00,  300.00, 250, 0.18,  5),
    ('SUV',           80.00,  500.00, 300, 0.22,  7),
    ('Pickup',        90.00,  600.00, 350, 0.25,  5),
    ('Van / Minibus', 110.00, 700.00, 400, 0.30, 15),
    ('Lujo',          150.00, 1000.00, 200, 0.35, 5);
