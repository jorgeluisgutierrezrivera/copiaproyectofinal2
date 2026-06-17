-- Módulo 03 — Clientes. Enums como VARCHAR (decisión GATE 1). Sin FK a usuarios (otra BD).
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE clientes (
    id                 UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre             VARCHAR(100)  NOT NULL,
    apellido           VARCHAR(100)  NOT NULL,
    email              VARCHAR(254)  UNIQUE,
    telefono           VARCHAR(20),
    celular            VARCHAR(20),
    nro_documento      VARCHAR(30)   NOT NULL UNIQUE,
    tipo_documento     VARCHAR(20)   NOT NULL DEFAULT 'ci',
    fecha_nacimiento   DATE,
    direccion          TEXT,
    ciudad             VARCHAR(100),
    departamento       VARCHAR(100),
    pais               VARCHAR(100)  NOT NULL DEFAULT 'Bolivia',
    referencia         TEXT,
    estado             VARCHAR(20)   NOT NULL DEFAULT 'activo',
    lista_negra        BOOLEAN       NOT NULL DEFAULT FALSE,
    motivo_lista_negra TEXT,
    notas_internas     TEXT,
    creado_por         UUID,
    created_at         TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_clientes_documento ON clientes(nro_documento);
CREATE INDEX idx_clientes_email     ON clientes(email);
CREATE INDEX idx_clientes_estado    ON clientes(estado);
CREATE INDEX idx_clientes_nombre    ON clientes(apellido, nombre);

CREATE TABLE documentos_cliente (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id        UUID         NOT NULL REFERENCES clientes(id) ON DELETE CASCADE,
    tipo_doc          VARCHAR(20)  NOT NULL,
    descripcion       VARCHAR(120),
    archivo_url       TEXT         NOT NULL,
    fecha_emision     DATE,
    fecha_vencimiento DATE,
    verificado        BOOLEAN      NOT NULL DEFAULT FALSE,
    verificado_por    UUID,
    verificado_at     TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_docs_cliente ON documentos_cliente(cliente_id);

CREATE TABLE historial_estado_cliente (
    id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id   UUID        NOT NULL REFERENCES clientes(id) ON DELETE CASCADE,
    estado_ant   VARCHAR(20),
    estado_nuevo VARCHAR(20) NOT NULL,
    motivo       TEXT,
    cambiado_por UUID,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_hist_cliente ON historial_estado_cliente(cliente_id);
