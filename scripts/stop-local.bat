@echo off
title Tailskart Local Stopper
echo Stopping Tailskart Local Environment...

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$pgData = Join-Path $env:USERPROFILE 'tools\pgdata';" ^
  "$pgCtl = Join-Path $env:USERPROFILE 'tools\pgsql\bin\pg_ctl.exe';" ^
  "if ((Test-Path $pgCtl) -and (Test-Path (Join-Path $pgData 'postmaster.pid'))) { Write-Host 'Stopping PostgreSQL gracefully...'; & $pgCtl -D $pgData stop -m fast 2>$null };" ^
  "foreach ($p in @(3000, 3001, 4000, 5432)) {" ^
  "  Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique | ForEach-Object {" ^
  "    Write-Host \"Stopping port $p (PID $_)...\";" ^
  "    Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue" ^
  "  }" ^
  "};" ^
  "Get-Process cmd -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -like '*Tailskart*' -and $_.MainWindowTitle -notlike '*Stopper*' } | ForEach-Object {" ^
  "  Stop-Process -Id $_.Id -Force -ErrorAction SilentlyContinue" ^
  "}"

echo.
echo All Tailskart local services stopped!
pause
