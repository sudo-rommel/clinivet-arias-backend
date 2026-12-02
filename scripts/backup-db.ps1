# Script de respaldo automatizado de PostgreSQL para Windows (Clinivet Arias)
# Requiere la variable de entorno DATABASE_URL y pg_dump en el PATH.

param(
    [string]$BackupDir = ".\backups",
    [int]$RetentionDays = 7
)

$ErrorActionPreference = "Stop"

if (-not $env:DATABASE_URL) {
    Write-Error "La variable de entorno DATABASE_URL no está definida."
    exit 1
}

if (-not (Test-Path $BackupDir)) {
    New-Item -ItemType Directory -Path $BackupDir | Out-Null
}

$Timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$BackupFile = Join-Path $BackupDir "clinivet_arias_$Timestamp.sql"

Write-Host "[INFO] Iniciando respaldo en $BackupFile..."
pg_dump $env:DATABASE_URL --no-owner --no-acl -f $BackupFile

$ZipFile = "$BackupFile.zip"
Compress-Archive -Path $BackupFile -DestinationPath $ZipFile -Force
Remove-Item $BackupFile

Write-Host "[INFO] Respaldo comprimido exitosamente: $ZipFile"

$LimitDate = (Get-Date).AddDays(-$RetentionDays)
Get-ChildItem -Path $BackupDir -Filter "clinivet_arias_*.sql.zip" |
    Where-Object { $_.LastWriteTime -lt $LimitDate } |
    Remove-Item -Force

Write-Host "[INFO] Política de retención ($RetentionDays días) aplicada."
