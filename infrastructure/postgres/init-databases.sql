-- ============================================================
--  init-databases.sql
--  Se ejecuta UNA vez, al primer arranque del contenedor de PostgreSQL
--  (docker-entrypoint-initdb.d). Crea las 11 bases vacías.
--  Las tablas de cada base las crea su microservicio vía Flyway.
-- ============================================================

CREATE DATABASE db_keycloak;
CREATE DATABASE db_auth;
CREATE DATABASE db_clientes;
CREATE DATABASE db_vehiculos;
CREATE DATABASE db_alquileres_v;
CREATE DATABASE db_inmuebles;
CREATE DATABASE db_arrendamientos;
CREATE DATABASE db_pagos;
CREATE DATABASE db_notif;
CREATE DATABASE db_audit;
CREATE DATABASE db_config;
