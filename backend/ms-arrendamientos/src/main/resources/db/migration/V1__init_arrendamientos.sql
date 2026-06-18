-- Módulo 07 — Arrendamientos. Enums como VARCHAR. Sin FK a otras BD (clientes/inmuebles/usuarios).
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE arrendamientos (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id        UUID          NOT NULL,
    inmueble_id       UUID          NOT NULL,
    usuario_id        UUID,
    fecha_inicio      DATE          NOT NULL,
    fecha_fin         DATE          NOT NULL,
    canon_mensual     NUMERIC(12,2) NOT NULL,
    deposito_pagado   NUMERIC(12,2) NOT NULL DEFAULT 0,
    dia_cobro         INT           NOT NULL DEFAULT 1,
    incremento_anual  NUMERIC(5,2)  NOT NULL DEFAULT 0,
    estado            VARCHAR(20)   NOT NULL DEFAULT 'activo',
    motivo_fin        TEXT,
    observaciones     TEXT,
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_fechas_i  CHECK (fecha_fin > fecha_inicio),
    CONSTRAINT ck_dia_cobro CHECK (dia_cobro BETWEEN 1 AND 28)
);

CREATE INDEX idx_arrend_cliente  ON arrendamientos(cliente_id);
CREATE INDEX idx_arrend_inmueble ON arrendamientos(inmueble_id);
CREATE INDEX idx_arrend_estado   ON arrendamientos(estado);

CREATE TABLE contratos_arrendamiento (
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    arrendamiento_id UUID        NOT NULL UNIQUE REFERENCES arrendamientos(id) ON DELETE CASCADE,
    nro_contrato     VARCHAR(40) NOT NULL UNIQUE,
    pdf_url          TEXT,
    firmado_cliente  BOOLEAN     NOT NULL DEFAULT FALSE,
    firmado_agente   BOOLEAN     NOT NULL DEFAULT FALSE,
    firmado_at       TIMESTAMPTZ,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE cuotas_arrendamiento (
    id                UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    arrendamiento_id  UUID          NOT NULL REFERENCES arrendamientos(id) ON DELETE CASCADE,
    mes               INT           NOT NULL,
    anio              INT           NOT NULL,
    fecha_vencimiento DATE          NOT NULL,
    monto             NUMERIC(12,2) NOT NULL,
    monto_mora        NUMERIC(10,2) NOT NULL DEFAULT 0,
    dias_mora         INT           NOT NULL DEFAULT 0,
    estado            VARCHAR(20)   NOT NULL DEFAULT 'pendiente',
    pagada_at         TIMESTAMPTZ,
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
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
    registrado_por   UUID,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_cargos_arrend ON cargos_adicionales_inmueble(arrendamiento_id);

CREATE TABLE inspecciones_inmueble (
    id                UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    arrendamiento_id  UUID         NOT NULL REFERENCES arrendamientos(id) ON DELETE CASCADE,
    tipo              VARCHAR(20)  NOT NULL,
    fecha             DATE         NOT NULL,
    descripcion       TEXT,
    condicion_general VARCHAR(30),
    fotos_url         TEXT,
    observaciones     TEXT,
    realizado_por     UUID,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_insp_arrend ON inspecciones_inmueble(arrendamiento_id);
