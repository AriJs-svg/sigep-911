@echo off
setlocal
cd /d "%~dp0"

set "JAR=%~dp0SIGEP-911-1.0.0.jar"
if not exist "%JAR%" set "JAR=%~dp0target\SIGEP-911-1.0.0.jar"

if not exist "%JAR%" (
    echo No se encontro SIGEP-911-1.0.0.jar.
    echo Ejecute scripts\crear-ejecutable.bat o mvn clean package.
    pause
    exit /b 1
)

echo Iniciando SIGEP-911...
java -Dsigep.home="%CD%" -jar "%JAR%"
if errorlevel 1 (
    echo.
    echo SIGEP-911 finalizo con un error. Revise el mensaje anterior.
    pause
)
endlocal
