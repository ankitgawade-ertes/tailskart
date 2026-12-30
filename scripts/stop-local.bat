@echo off
setlocal EnableDelayedExpansion
title Tailskart Local Stopper

set "TOOLS_DIR=%USERPROFILE%\tools"
if exist "%TOOLS_DIR%\pgsql\bin" set "PATH=%TOOLS_DIR%\pgsql\bin;!PATH!"

echo Stopping Tailskart Local Environment...

:: 1. Stop Storefront (3000), Admin (3001), Backend (4000) by port
for %%P in (3000 3001 4000) do (
    for /f "tokens=5" %%A in ('netstat -ano ^| findstr ":%%P " ^| findstr "LISTENING"') do (
        echo Stopping process on port %%P (PID %%A)...
        taskkill /PID %%A /T /F >nul 2>&1
    )
)

:: 2. Gracefully stop PostgreSQL (5432)
if exist "%TOOLS_DIR%\pgdata\postmaster.pid" (
    echo Stopping PostgreSQL gracefully...
    pg_ctl.exe -D "%TOOLS_DIR%\pgdata" stop -m fast >nul 2>&1
)
for /f "tokens=5" %%A in ('netstat -ano ^| findstr ":5432 " ^| findstr "LISTENING"') do (
    echo Stopping PostgreSQL on port 5432 (PID %%A)...
    taskkill /PID %%A /T /F >nul 2>&1
)

echo.
echo All Tailskart local services stopped!
pause
