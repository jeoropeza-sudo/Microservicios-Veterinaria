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

docker info >nul 2>&1
if errorlevel 1 (
    echo No se detecta Docker en ejecucion. Abre Docker Desktop y vuelve a intentar.
    pause
    exit /b 1
)

docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml config --quiet
if errorlevel 1 goto :error

set "NEED_BUILD=0"
for /f "usebackq delims=" %%I in (`docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml config --images`) do (
    docker image inspect "%%I" >nul 2>&1
    if errorlevel 1 set "NEED_BUILD=1"
)

if "%NEED_BUILD%"=="1" (
    echo Faltan imagenes Docker. Se construiran las necesarias; puede tardar la primera vez.
    docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml up --build -d
) else (
    echo Se usaran las imagenes Docker existentes.
    docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml up -d
)
if errorlevel 1 goto :error

docker compose --env-file docker\.env -f docker-compose.yml -f docker-compose.frontend.yml ps
start "" "http://localhost:3000"
echo Proyecto iniciado. Para detenerlo, usa Docker Desktop o el comando docker compose down.
pause
exit /b 0

:error
echo No se pudo iniciar el proyecto. Revisa el error anterior o los logs en Docker Desktop.
pause
exit /b 1
