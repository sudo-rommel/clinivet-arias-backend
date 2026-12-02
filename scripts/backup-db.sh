#!/usr/bin/env bash
set -euo pipefail

# Script de respaldo automatizado de PostgreSQL (Clinivet Arias)
# Requiere la variable de entorno DATABASE_URL y el cliente pg_dump instalado.

BACKUP_DIR="${BACKUP_DIR:-./backups}"
RETENTION_DAYS="${RETENTION_DAYS:-7}"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
BACKUP_FILE="${BACKUP_DIR}/clinivet_arias_${TIMESTAMP}.sql.gz"

if [ -z "${DATABASE_URL:-}" ]; then
  echo "[ERROR] La variable de entorno DATABASE_URL no está definida."
  exit 1
fi

mkdir -p "${BACKUP_DIR}"

echo "[INFO] Iniciando respaldo de base de datos en ${BACKUP_FILE}..."
pg_dump "${DATABASE_URL}" --no-owner --no-acl | gzip > "${BACKUP_FILE}"

echo "[INFO] Respaldo generado exitosamente: $(du -h "${BACKUP_FILE}" | cut -f1)"

echo "[INFO] Aplicando política de retención (${RETENTION_DAYS} días)..."
find "${BACKUP_DIR}" -name "clinivet_arias_*.sql.gz" -type f -mtime +"${RETENTION_DAYS}" -delete

echo "[INFO] Proceso de backup finalizado."
