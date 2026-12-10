@echo off
setlocal
cd /d "%~dp0"

set "CONFIG_CREATED=0"
if not exist "docker\.env" (
    copy /y "docker\.env.example" "docker\.env" >nul
    if errorlevel 1 goto :error
    set "CONFIG_CREATED=1"
)
if not exist "docker\app.env" (
    copy /y "docker\app.env.example" "docker\app.env" >nul
    if errorlevel 1 goto :error
    set "CONFIG_CREATED=1"
)

if "%CONFIG_CREATED%"=="1" (
    echo Se crearon los archivos de configuracion locales.
    echo Revisa y guarda ambos archivos antes de iniciar el proyecto.
    start "" notepad "%CD%\docker\.env"
    start "" notepad "%CD%\docker\app.env"
    pause
    exit /b 0
)

if not defined FRONTEND_HOST_PORT (
    set "FRONTEND_HOST_PORT=3000"
    for /f "usebackq tokens=1,* delims==" %%A in ("docker\.env") do (
        if /i "%%A"=="FRONTEND_HOST_PORT" set "FRONTEND_HOST_PORT=%%~B"
    )
)
if not defined FRONTEND_HOST_PORT set "FRONTEND_HOST_PORT=3000"

docker info >nul 2>&1
if errorlevel 1 (
    echo No se detecta Docker en ejecucion. Abre Docker Desktop y vuelve a intentar.
    pause
    exit /b 1
)

where curl.exe >nul 2>&1
if errorlevel 1 (
    echo No se encontro curl.exe, necesario para comprobar que el frontend este listo.
    pause
    exit /b 1
)

docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml config --quiet
if errorlevel 1 goto :error

echo Construyendo o actualizando las imagenes Docker...
docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml up --build -d
if errorlevel 1 goto :error

echo Esperando a que el frontend responda en el puerto %FRONTEND_HOST_PORT%...
set "WAIT_ATTEMPTS=0"

:wait_frontend
curl.exe --fail --location --silent --show-error --connect-timeout 2 --max-time 5 "http://localhost:%FRONTEND_HOST_PORT%/" >nul 2>&1
if not errorlevel 1 goto :frontend_ready
set /a WAIT_ATTEMPTS+=1
if %WAIT_ATTEMPTS% GEQ 30 goto :frontend_timeout
timeout /t 2 /nobreak >nul
goto :wait_frontend

:frontend_ready
docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml ps
start "" "http://localhost:%FRONTEND_HOST_PORT%/"
echo Proyecto iniciado. Para detenerlo, usa Docker Desktop o el comando docker compose down.
pause
exit /b 0

:frontend_timeout
echo El frontend no respondio despues de 30 intentos. Revisa el estado y los logs de Docker.
docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml logs --tail 50 frontend
goto :error

:error
echo No se pudo iniciar el proyecto. Revisa el error anterior o los logs en Docker Desktop.
pause
exit /b 1
