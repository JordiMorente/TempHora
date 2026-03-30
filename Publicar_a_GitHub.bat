@echo off
set REPO_URL=https://github.com/JordiMorente/TempHora.git
set GIT_PATH="C:\Program Files\Microsoft Visual Studio\2022\Community\Common7\IDE\CommonExtensions\Microsoft\TeamFoundation\Team Explorer\Git\mingw64\bin\git.exe"

echo Verificando si git esta instalado...
%GIT_PATH% --version >nul 2>&1
if %errorlevel% neq 0 (
    where git >nul 2>&1
    if %errorlevel% neq 0 (
        echo [ERROR] Git no esta en la ruta de Visual Studio ni en el PATH.
        echo Por favor instala git o asegurate de que este disponible.
        pause
        exit /b
    ) else (
        set GIT_PATH=git
    )
)

echo Inicializando repositorio git en la raiz...
if not exist .git (
    %GIT_PATH% init
)

echo Anadiendo archivos...
%GIT_PATH% add .

echo Realizando el primer commit...
%GIT_PATH% commit -m "Initial commit including Backend, Frontend, and Mobile"

echo Configurando el remoto origin...
%GIT_PATH% remote remove origin >nul 2>&1
%GIT_PATH% remote add origin %REPO_URL%

echo Intentando subir al repositorio (asegurate de haber creado el repo en GitHub primero)...
%GIT_PATH% push -u origin main

if %errorlevel% neq 0 (
    echo [ERROR] Fallo al subir. Es posible que debas cambiar la rama de 'main' a 'master' o autenticarte.
    %GIT_PATH% push -u origin master
)

echo Proceso completado.
pause
