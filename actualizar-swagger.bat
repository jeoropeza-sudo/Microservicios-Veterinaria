@echo off
setlocal
cd /d "%~dp0"

if not exist "docker\.env" (
    echo No existe docker\.env. Ejecuta primero iniciar-veterinaria.bat.
    pause
    exit /b 1
)
if not exist "docker\app.env" (
    echo No existe docker\app.env. Ejecuta primero iniciar-veterinaria.bat.
    pause
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
    echo No se detecta Docker en ejecucion. Abre Docker Desktop y vuelve a intentar.
    pause
    exit /b 1
)

set "COMPOSE=docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml"
%COMPOSE% config --quiet
if errorlevel 1 goto :error

echo Reconstruyendo los servicios para que Swagger use el Gateway.
echo Esto requiere internet para descargar Maven y puede tardar varios minutos.
%COMPOSE% build ms-auth ms-usuarios ms-productos ms-servicios ms-consulta ms-ordenes ms-reserva
if errorlevel 1 goto :error

%COMPOSE% up -d
if errorlevel 1 goto :error

%COMPOSE% ps
echo Actualizacion completada. Recarga Swagger en el navegador.
pause
exit /b 0

:error
echo No se pudo actualizar Swagger. Revisa Docker Desktop y los errores anteriores.
pause
exit /b 1
