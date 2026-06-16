# infrastructure/minio/

Los buckets base de MinIO se crean automáticamente al arrancar, mediante el contenedor de un solo
uso `minio-init` (imagen `minio/mc`) definido en `docker-compose.yml`:

- `contratos`  — PDFs de contratos de vehículo e inmueble
- `recibos`    — PDFs de recibos de pago
- `imagenes`   — imágenes de vehículos e inmuebles
- `documentos` — documentos adjuntos de clientes

Consola web: http://localhost:9001 (minioadmin / minioadmin).
