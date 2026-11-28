#!/bin/sh
# Uso: ./servidor.sh [PUERTO]     (por defecto 5555). Sin Docker, para pruebas rápidas.
cd "$(dirname "$0")"
exec java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar servidor.jar "$@"
