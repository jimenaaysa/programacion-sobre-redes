#!/bin/sh
# Compila y arma cliente.jar / servidor.jar (requiere JDK 17 o superior).
# --release 17 asegura que los .jar corran también en la VM con OpenJDK 17.
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 --release 17 -d out $(find src -name '*.java')
jar cfe cliente.jar batallanaval.cliente.MainCliente -C out .
jar cfe servidor.jar batallanaval.servidor.MainServidor -C out .
rm -rf out
echo "Listo: cliente.jar y servidor.jar"
