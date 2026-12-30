@echo off
setlocal EnableDelayedExpansion
title Tailskart Local Launcher

set "REPO_ROOT=%~dp0.."
set "TOOLS_DIR=%USERPROFILE%\tools"

:: Find portable JDK 25 if present
for /d %%D in ("%TOOLS_DIR%\jdk-25*") do (
    set "JAVA_HOME=%%~fD"
    set "PATH=%%~fD\bin;!PATH!"
)
if exist "%TOOLS_DIR%\pgsql\bin" set "PATH=%TOOLS_DIR%\pgsql\bin;!PATH!"

echo Starting Tailskart Local Environment...

:: 1. Start PostgreSQL if port 5432 is not listening and portable pgdata exists
netstat -ano | findstr ":5432 " | findstr "LISTENING" >nul
if errorlevel 1 (
    if exist "%TOOLS_DIR%\pgdata" (
        start "1. Tailskart PostgreSQL (5432)" cmd /k "postgres.exe -D "%TOOLS_DIR%\pgdata" -p 5432"
        timeout /t 3 /nobreak >nul
    )
)

:: 2. Start Backend API (4000)
start "2. Tailskart Backend API (4000)" cmd /k "cd /d "%REPO_ROOT%\backend" && mvn spring-boot:run"

:: 3. Start Client Storefront (3000)
start "3. Tailskart Storefront (3000)" cmd /k "cd /d "%REPO_ROOT%\client-frontend" && npm run dev"

:: 4. Start Admin Panel (3001)
start "4. Tailskart Admin Panel (3001)" cmd /k "cd /d "%REPO_ROOT%\admin-frontend" && npm run dev"

echo.
echo All services launched:
echo   Storefront : http://localhost:3000
echo   Admin      : http://localhost:3001
echo   Backend    : http://localhost:4000
echo   PostgreSQL : localhost:5432 (db: tailskart, user: postgres, pass: postgres)
pause
