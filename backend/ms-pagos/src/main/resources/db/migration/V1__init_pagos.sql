-- Módulo 08 — Pagos (genérico). Enums como VARCHAR. Sin FK a otras BD (clientes/usuarios/referencias).
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE pagos (
    id                 UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id         UUID          NOT NULL,
    tipo_origen        VARCHAR(30)   NOT NULL,
    referencia_id      UUID          NOT NULL,
    tipo_pago          VARCHAR(20)   NOT NULL,
    metodo_pago        VARCHAR(20)   NOT NULL,
    monto              NUMERIC(12,2) NOT NULL,
    estado             VARCHAR(20)   NOT NULL DEFAULT 'procesado',
    referencia_externa VARCHAR(120),
    notas              TEXT,
    registrado_por     UUID,
    pagado_at          TIMESTAMPTZ,
    created_at         TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_monto_positivo CHECK (monto > 0)
);

CREATE INDEX idx_pagos_cliente ON pagos(cliente_id);
CREATE INDEX idx_pagos_origen  ON pagos(tipo_origen, referencia_id);
CREATE INDEX idx_pagos_estado  ON pagos(estado);
CREATE INDEX idx_pagos_fecha   ON pagos(pagado_at);

CREATE TABLE recibos (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pago_id     UUID        NOT NULL UNIQUE REFERENCES pagos(id) ON DELETE CASCADE,
    nro_recibo  VARCHAR(40) NOT NULL UNIQUE,
    pdf_url     TEXT,
    emitido_por UUID,
    emitido_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
