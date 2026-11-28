# Batalla Naval multijugador por consola (Java, Sockets TCP)

Servidor + cliente por consola, 2 jugadores por partida, varias partidas simultáneas.
Usa solo lo visto en clase: `ServerSocket`/`Socket`, `Thread` (uno por cliente), `ConcurrentHashMap`,
`AtomicBoolean`, `synchronized`, `ObjectInputStream`/`ObjectOutputStream` con objetos `Serializable`
y la clase `Colores` (ANSI) del material.

## Estructura

```
src/main/java/batallanaval/
  modelo/     TipoCelda, Celda, Barco, Tablero, Flota        (reglas del juego)
  protocolo/  Mensaje, TipoMensaje, PosicionBarco            (objetos serializables que viajan por la red)
  servidor/   MainServidor, Servidor, Jugador, Partida, Historial
  cliente/    MainCliente, Cliente
  util/       Colores (paleta ANSI), Consola (mensajes del sistema con formato)
Dockerfile, docker-compose.yml                               (servidor dockerizado)
compilar.sh / compilar.bat, cliente.sh / cliente.bat, servidor.sh
GUIA_REDES.md                                                (Docker + VM Debian, paso a paso)
PRUEBAS_FUNCIONAMIENTO.md                                    (guía de prueba y capturas para un tester)
```

## Cómo funciona

* **Servidor**: `Servidor` acepta conexiones y lanza un hilo `Jugador` por cada una. Luego del login
  (nickname único) el jugador entra a la **sala de espera**; al llegar el segundo se crea una `Partida`
  para ese par. Cada partida es independiente, así que puede haber muchas a la vez.
* **Consistencia entre hilos**: los dos hilos de una partida entran por `Partida.procesar()`, que es
  `synchronized`; la escritura en cada socket también está sincronizada (y si falla, el cierre se hace
  fuera de ese candado para evitar un deadlock con la partida).
* **Validación**: el servidor reconstruye la flota recibida en su propio `Tablero`, valida turnos y
  coordenadas, y es quien decide agua / impacto / hundido y el ganador. El cliente nunca ve los barcos del rival.
* **Cliente**: pide IP y puerto (o `./cliente.sh IP PUERTO`), coloca los barcos (manual o `auto`), muestra
  tu flota y el radar enemigo lado a lado, y dispara en tu turno. Distingue errores de conexión
  (servidor apagado, IP inexistente, sin respuesta / firewall).
* **Extras**: sala de espera, chat (`/chat hola`), historial en `historial.txt`, múltiples partidas,
  victoria por abandono si el oponente se desconecta.

### Símbolos y colores

| Símbolo | Significado | Color |
|---|---|---|
| `~` | agua sin descubrir | azul |
| `B` | barco propio (solo en tu tablero) | verde |
| `X` | impacto | blanco sobre fondo rojo |
| `O` | disparo al agua | gris claro |

Mensajes del sistema con etiqueta: `[SISTEMA]`, `[OK]`, `[AVISO]`, `[ERROR]`, `[TURNO]`, `[RADAR]`, `[CHAT]`, `[ESPERA]`.
Los logs del servidor llevan hora: `21:24:01 [PARTIDA] #1: Ana vs Beto`.

### Protocolo (todo es un `Mensaje` serializado)

| Mensaje | Sentido | Datos |
|---|---|---|
| LOGIN / LOGIN_OK / LOGIN_ERROR | C→S / S→C | nickname |
| ESPERA, PARTIDA_ENCONTRADA | S→C | nick del oponente |
| COLOCAR_BARCOS, BARCOS_LISTOS | S→C, C→S | lista de `PosicionBarco` |
| ESPERAR_OPONENTE, INICIO_JUEGO | S→C | |
| TU_TURNO, TURNO_OPONENTE | S→C | |
| DISPARO | C→S | fila, columna |
| RESULTADO_DISPARO / DISPARO_RECIBIDO | S→C | fila, columna, resultado, barco hundido |
| FIN_PARTIDA, OPONENTE_DESCONECTADO | S→C | VICTORIA / DERROTA |
| CHAT, ERROR, SALIR | | texto |

## Ejecutar sin Docker

```sh
./compilar.sh                       # necesita JDK 17+  (en Windows: compilar.bat)
./servidor.sh 5555                  # una terminal
./cliente.sh localhost 5555         # otras dos terminales  (en Windows: cliente.bat localhost 5555)
```

Coordenadas: columna A-J + fila 1-10 (`B5`). Colocación: `A1 H` (horizontal) o `D4 V` (vertical); `auto` completa al azar.
Comandos durante la partida: `/chat texto`, `/ayuda`, `/salir`.

> En Windows usá **Windows Terminal** o PowerShell para ver bien los colores y los marcos.

## Servidor con Docker Compose

```sh
docker compose up -d --build
docker compose logs -f
docker compose exec servidor cat /app/data/historial.txt   # historial de partidas
docker compose down
```

El puerto 5555 queda publicado en el host; el historial vive en un volumen.

## VM con Debian y prueba en red

Ver **GUIA_REDES.md**: instalación de Debian 13 (netinst, sin escritorio), JDK (`default-jdk-headless`), copia del cliente
y partida entre la VM y la PC donde corre el servidor en Docker.
Para quien solo tiene que probar y sacar capturas: **PRUEBAS_FUNCIONAMIENTO.md**.

## Checklist de pruebas (completar con capturas en la carpeta Capturas/)

- [ ] `docker compose ps` muestra el servidor en estado *running*
- [ ] `java -version` dentro de la VM Debian
- [ ] `ip a` en la VM y `ipconfig` / `ip a` en la PC (misma red)
- [ ] Partida completa VM vs PC (con chat) y `docker compose logs` mostrando `[PARTIDA]`
- [ ] `historial.txt` con la partida registrada
