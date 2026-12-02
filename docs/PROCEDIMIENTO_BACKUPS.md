# Procedimiento de Backups Programados y Cron Jobs — Clinivet Arias

## 1. Tareas Programadas en Aplicación (Cron Jobs)
Implementadas en `com.clinivet.arias.scheduler.ClinivetScheduledTasks` con `@EnableScheduling`:
- **`verificarStockMinimoDiario` (`0 0 8 * * *`):** Se ejecuta todos los días a las 08:00 AM para detectar medicamentos activos con stock igual o menor al mínimo y registrar alertas en los logs.
- **`resumenOperativoNocturno` (`0 0 2 * * *`):** Se ejecuta todos los días a las 02:00 AM para registrar el conteo operativo de citas y catálogo.

## 2. Respaldo Automatizado de Base de Datos
- **Script Linux/CI:** `scripts/backup-db.sh` (usa `pg_dump` + compresión `gzip` + retención de 7 días).
- **Script Windows:** `scripts/backup-db.ps1` (usa `pg_dump` + compresión `.zip` + retención de 7 días).
- **Automatización en la Nube:** `.github/workflows/backup-programado.yml` ejecuta `backup-db.sh` todos los días a las `02:00 UTC` usando el secreto `DATABASE_URL` de GitHub Actions y almacena el respaldo por 7 días.

## 3. Procedimiento de Restauración
Para restaurar un respaldo generado en PostgreSQL:
```bash
gunzip -c backups/clinivet_arias_YYYYMMDD_HHMMSS.sql.gz | psql "$DATABASE_URL"
```
