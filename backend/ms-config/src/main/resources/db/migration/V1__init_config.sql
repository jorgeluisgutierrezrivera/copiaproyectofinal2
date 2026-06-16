-- Módulo 01 — Config. Tabla clave-valor + parámetros semilla.
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE configuracion (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    clave       VARCHAR(80) NOT NULL UNIQUE,
    valor       TEXT        NOT NULL,
    descripcion TEXT,
    updated_by  UUID,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO configuracion (clave, valor, descripcion) VALUES
    ('moneda',             'BOB',                   'Moneda base del sistema'),
    ('tasa_mora_diaria',   '0.5',                   '% mora diaria sobre cuota vencida'),
    ('dias_gracia_mora',   '3',                     'Días de gracia antes de aplicar mora'),
    ('prefijo_contrato_v', 'ALQ',                   'Prefijo contratos de vehículo'),
    ('prefijo_contrato_i', 'ARR',                   'Prefijo contratos de inmueble'),
    ('prefijo_recibo',     'REC',                   'Prefijo para recibos de pago'),
    ('email_remitente',    'sistema@empresa.com',   'Email para notificaciones'),
    ('nombre_empresa',     'Empresa de Alquileres', 'Nombre del negocio'),
    ('keycloak_realm',     'alquileres',            'Realm de Keycloak');
