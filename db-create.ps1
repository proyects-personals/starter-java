# ===== CREAR USUARIO, BASE DE DATOS Y PERMISOS =====
# Crea el usuario 'banking' y la base de datos 'banking'.
# Las TABLAS las crea Flyway automaticamente al arrancar la app
# (migraciones V1 esquema + V2 seeders).

$psql = "C:\Program Files\PostgreSQL\16\bin\psql.exe"
if (-not (Test-Path $psql)) {
  Write-Error "psql no encontrado en $psql. Ajusta la ruta en este script."
  exit 1
}

$env:PGPASSWORD = "postgres"

Write-Output "=== Creando usuario 'banking' (si no existe) ==="
& $psql -h localhost -U postgres -tc "SELECT 1 FROM pg_roles WHERE rolname='banking';" | Out-Null
if ($LASTEXITCODE -eq 0) {
  $exists = & $psql -h localhost -U postgres -tc "SELECT COUNT(*) FROM pg_roles WHERE rolname='banking';" 2>$null
  if ($exists -notmatch "1") {
    & $psql -h localhost -U postgres -c "CREATE USER banking WITH PASSWORD 'postgres';"
  } else {
    Write-Output "El usuario 'banking' ya existe. Omitido."
  }
}

Write-Output "=== Creando base de datos 'banking' (si no existe) ==="
$dbExists = & $psql -h localhost -U postgres -tc "SELECT COUNT(*) FROM pg_database WHERE datname='banking';" 2>$null
if ($dbExists -notmatch "1") {
  & $psql -h localhost -U postgres -c "CREATE DATABASE banking OWNER banking;"
} else {
  Write-Output "La base de datos 'banking' ya existe. Omitido."
}

Write-Output "=== Otorgando permisos en el schema public ==="
& $psql -h localhost -U postgres -d banking -c "GRANT ALL ON SCHEMA public TO banking;"

Write-Output ""
Write-Output "Listo. Base de datos creada (sin tablas: las crea Flyway al arrancar)."
Write-Output "Siguiente paso: .\gradlew.bat bootRun"
