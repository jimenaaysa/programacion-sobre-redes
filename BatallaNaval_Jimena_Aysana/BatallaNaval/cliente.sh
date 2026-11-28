#!/bin/sh
# Uso: ./cliente.sh [IP_SERVIDOR] [PUERTO]     (sin argumentos, los pide por consola)
cd "$(dirname "$0")"
exec java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar cliente.jar "$@"
