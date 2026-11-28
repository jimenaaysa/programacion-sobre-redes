@echo off
rem Compila y arma cliente.jar / servidor.jar en Windows (requiere JDK 17 o superior en el PATH).
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 --release 17 -d out @fuentes.txt || goto error
jar cfe cliente.jar batallanaval.cliente.MainCliente -C out . || goto error
jar cfe servidor.jar batallanaval.servidor.MainServidor -C out . || goto error
del fuentes.txt
rmdir /s /q out
echo Listo: cliente.jar y servidor.jar
exit /b 0
:error
echo Error al compilar.
exit /b 1
