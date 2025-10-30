@echo off
REM Script para compilar y ejecutar EcoLogistics Integration Prototype
REM Uso: build-and-run.bat [compile|run|clean|package]

setlocal enabledelayedexpansion

set COLOR_RESET=
set COLOR_GREEN=[92m
set COLOR_BLUE=[94m
set COLOR_YELLOW=[93m
set COLOR_RED=[91m

echo.
echo ============================================================
echo EcoLogistics Integration Prototype - Build & Run Script
echo ============================================================
echo.

if "%1"=="" (
    echo Uso: build-and-run.bat [comando]
    echo.
    echo Comandos disponibles:
    echo   compile  - Compilar el proyecto (mvn clean package^)
    echo   run      - Ejecutar la aplicacion (mvn spring-boot:run^)
    echo   clean    - Limpiar archivos generados (mvn clean^)
    echo   package  - Generar JAR ejecutable (mvn package^)
    echo   jar      - Ejecutar JAR generado
    echo   help     - Mostrar esta ayuda
    echo.
    goto end
)

REM Verificar si Maven está instalado
where mvn >nul 2>nul
if errorlevel 1 (
    echo.
    echo [ERROR] Maven no está instalado o no se encuentra en el PATH
    echo Por favor instale Maven desde: https://maven.apache.org
    echo.
    goto end
)

REM Verificar si Java 17+ está instalado
for /f "tokens=*" %%i in ('java -version 2^>^&1 ^| find "version"') do set JAVA_VERSION=%%i
echo [INFO] %JAVA_VERSION%

echo.
echo ============================================================
echo.

if /i "%1"=="compile" (
    echo Compilando proyecto con Maven...
    call mvn clean package
    if errorlevel 0 (
        echo.
        echo [SUCCESS] Compilación completada
        echo JAR generado en: target\ecologistics-integration-1.0.0.jar
    ) else (
        echo [ERROR] La compilación falló
    )
    goto end
)

if /i "%1"=="run" (
    echo Ejecutando aplicación...
    echo.
    echo La aplicación estará disponible en:
    echo   - API: http://localhost:8081/envios
    echo   - Swagger UI: http://localhost:8081/swagger-ui.html
    echo   - API Docs: http://localhost:8081/v3/api-docs
    echo.
    echo Presione Ctrl+C para detener la aplicación
    echo.
    call mvn spring-boot:run
    goto end
)

if /i "%1"=="clean" (
    echo Limpiando proyecto...
    call mvn clean
    if errorlevel 0 (
        echo [SUCCESS] Proyecto limpiado
    ) else (
        echo [ERROR] Fallo al limpiar
    )
    goto end
)

if /i "%1"=="package" (
    echo Generando JAR ejecutable...
    call mvn clean package -DskipTests
    if errorlevel 0 (
        echo.
        echo [SUCCESS] JAR generado exitosamente
        echo Archivo: target\ecologistics-integration-1.0.0.jar
        echo.
        echo Para ejecutar:
        echo   java -jar target\ecologistics-integration-1.0.0.jar
    ) else (
        echo [ERROR] Fallo al generar JAR
    )
    goto end
)

if /i "%1"=="jar" (
    if not exist "target\ecologistics-integration-1.0.0.jar" (
        echo [ERROR] JAR no encontrado. Primero ejecute:
        echo   build-and-run.bat package
        echo.
        goto end
    )
    echo Ejecutando JAR...
    echo.
    echo La aplicación estará disponible en:
    echo   - API: http://localhost:8081/envios
    echo   - Swagger UI: http://localhost:8081/swagger-ui.html
    echo   - API Docs: http://localhost:8081/v3/api-docs
    echo.
    echo Presione Ctrl+C para detener
    echo.
    java -jar target\ecologistics-integration-1.0.0.jar
    goto end
)

if /i "%1"=="help" (
    echo.
    echo Comandos disponibles:
    echo.
    echo   compile - Compilar proyecto: mvn clean package
    echo   run     - Ejecutar con Maven: mvn spring-boot:run
    echo   clean   - Limpiar: mvn clean
    echo   package - Generar JAR: mvn package
    echo   jar     - Ejecutar JAR generado
    echo   help    - Mostrar esta ayuda
    echo.
    echo Ejemplos:
    echo   build-and-run.bat compile
    echo   build-and-run.bat run
    echo   build-and-run.bat jar
    echo.
    goto end
)

echo [ERROR] Comando desconocido: %1
echo Escriba: build-and-run.bat help

:end
endlocal
