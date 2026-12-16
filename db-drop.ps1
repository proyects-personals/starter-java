# ===== BORRAR BASE DE DATOS COMPLETA =====
# Elimina la base de datos 'banking' con todos sus datos.
# La app no arrancara hasta que ejecutes db-create.ps1 y ./gradlew bootRun.

Write-Output "=== Deteniendo la aplicacion si esta corriendo ==="
Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue |
  ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }

$psql = "C:\Program Files\PostgreSQL\16\bin\psql.exe"
if (-not (Test-Path $psql)) {
  Write-Error "psql no encontrado en $psql. Ajusta la ruta en este script."
  exit 1
}

Write-Output "=== Eliminando base de datos 'banking' ==="
$env:PGPASSWORD = "postgres"
& $psql -h localhost -U postgres -c "DROP DATABASE IF EXISTS banking;"

Write-Output ""
Write-Output "Listo. Base de datos eliminada."
Write-Output "Siguiente paso: .\db-create.ps1  y luego  .\gradlew.bat bootRun"
