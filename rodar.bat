@echo off
cd /d "%~dp0"
java -cp bin main.Main
if errorlevel 1 (
    echo.
    echo ERRO ao iniciar o EducaGest. Verifique se o Java esta instalado.
    pause
)
