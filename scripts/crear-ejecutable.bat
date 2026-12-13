@echo off
setlocal
cd /d "%~dp0.."

echo Compilando SIGEP-911...
call mvn clean package
if errorlevel 1 (
    echo.
    echo La compilacion fallo. Revise los mensajes de Maven.
    pause
    exit /b 1
)

if not exist "dist" mkdir "dist"
copy /Y "target\SIGEP-911-1.0.0.jar" "dist\" >nul
copy /Y "iniciar.bat" "dist\" >nul
copy /Y "README.md" "dist\LEEME.md" >nul

echo.
echo Ejecutable preparado en la carpeta dist.
echo Abra dist\iniciar.bat para ejecutar SIGEP-911.
pause
endlocal
