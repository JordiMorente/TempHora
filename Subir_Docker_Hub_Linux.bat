@echo off
set USERNAME=jmorente
echo [INFO] Iniciando proceso de subida a Docker Hub para imagenes LINUX (Usuario: %USERNAME%)

:: Paso 1: Login
echo [1/4] Comprobando inicio de sesion en Docker...
docker login

:: Paso 2: Construir imagenes Linux
:: Nota: Se utiliza el archivo Dockerfile.linux creado especificamente para entornos Linux
::       Si estas en Windows, Docker Desktop debe estar en modo "Linux Containers".

echo [2/4] Construyendo imagen Linux de Frontend...
docker build --platform linux/amd64 -f ./FRONT/temphora/Dockerfile.linux -t %USERNAME%/temphora_frontend_linux:latest ./FRONT/temphora
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Error construyendo la imagen frontend linux
    pause
    exit /b %ERRORLEVEL%
)

echo [2/4] Construyendo imagen Linux de Backend...
docker build --platform linux/amd64 -f ./BACK/JwtAuth/Dockerfile.linux -t %USERNAME%/temphora_backend_linux:latest ./BACK/JwtAuth
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Error construyendo la imagen backend linux
    pause
    exit /b %ERRORLEVEL%
)

:: Paso 3: Subir imagenes
echo [3/4] Subiendo imagen de Frontend a Docker Hub...
docker push %USERNAME%/temphora_frontend_linux:latest
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Error subiendo la imagen frontend linux
    pause
    exit /b %ERRORLEVEL%
)

echo [3/4] Subiendo imagen de Backend a Docker Hub...
docker push %USERNAME%/temphora_backend_linux:latest
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Error subiendo la imagen backend linux
    pause
    exit /b %ERRORLEVEL%
)

:: Fin
echo [4/4] Proceso finalizado con exito (Imagenes Linux subidas).
pause
