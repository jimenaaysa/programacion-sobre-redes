@echo off
rem Uso: cliente.bat [IP_SERVIDOR] [PUERTO]
rem Recomendado: abrirlo desde Windows Terminal o PowerShell para ver los colores.
chcp 65001 >nul
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -jar cliente.jar %*
