# Prueba de funcionamiento: VM Debian (cliente) vs PC principal (servidor en Docker)

Objetivo: jugar **una partida completa** entre un cliente que corre dentro de la máquina virtual
y otro que corre en tu PC, con el servidor en Docker, y sacar **6 capturas** para la entrega.

```
 TU PC (Windows)                                      MÁQUINA VIRTUAL Debian
 ├─ Docker: servidor en el puerto 5555   ◄──────────  cliente (Jugador 1)
 └─ cliente (Jugador 2)
```

Tiempo estimado: 30 a 40 minutos la primera vez (la descarga de Docker y la partida son lo que más tarda).

---

## 0. Qué necesitás tener

| Cosa | Para qué | Cómo comprobarlo |
|---|---|---|
| **Docker Desktop** | levantar el servidor | abrilo y esperá a que diga *Engine running* |
| **VirtualBox** | abrir la VM | Menú Inicio → VirtualBox |
| **Java (JDK 17 o superior)** | ejecutar el cliente en tu PC | en PowerShell: `java -version` |
| La carpeta **BatallaNaval** (el proyecto) | servidor y cliente | tiene que estar `docker-compose.yml` adentro |
| El archivo **.ova** de la VM | la máquina virtual con Debian | |

- Si `java -version` da error, instalá un JDK (por ejemplo *Temurin 17* desde adoptium.net), cerrá y abrí PowerShell, y probá otra vez.
- Contraseña del usuario `jugador` de la VM: `1234`.

> **Cómo sacar las capturas: 1.`Win + Shift + S`, elegí la zona, y pegala en un Word (`Ctrl + V`). Que se lea el texto.

---

## 1. Importar la máquina virtual (una sola vez)

1. Abrí VirtualBox → **Archivo → Importar servicio virtualizado…**
2. Elegí el archivo `.ova`(Está en la carpeta OVA/) y apretá *Siguiente*.
3. En la pantalla de configuración, marcá **"Generar nuevas direcciones MAC para todos los adaptadores de red"**.
4. Apretá **Importar** y esperá (puede tardar varios minutos).
5. Verificá la red: seleccioná la VM → **Configuración → Red → Adaptador 1** → debe decir **NAT**.

No la enciendas todavía.

---

## 2. Levantar el servidor con Docker

1. Abrí **Docker Desktop** y esperá a que termine de iniciar.
2. Abrí **PowerShell** en la carpeta del proyecto (en el Explorador, entrá a `BatallaNaval`, hacé clic derecho en un espacio vacío → *Abrir en Terminal*).
3. Ejecutá:
   ```powershell
   docker compose up -d --build
   ```
   La primera vez descarga imágenes y compila el servidor (necesita internet y puede tardar unos minutos). Tiene que terminar sin errores.
4. Comprobá que está funcionando:
   ```powershell
   docker compose ps
   docker compose logs
   ```
   - `docker compose ps` debe mostrar el servicio en estado **Up** (o *running*) con `0.0.0.0:5555->5555/tcp`.
   - `docker compose logs` debe mostrar una línea como `[SERVIDOR] Escuchando en el puerto 5555`.

> ### 📸 CAPTURA 1: servidor en Docker
> Una sola captura de PowerShell con la salida de `docker compose ps` y `docker compose logs`.

---

## 3. Averiguar la IP de tu PC

En PowerShell:
```powershell
ipconfig
```
Buscá el adaptador que usás para internet (**Adaptador de LAN inalámbrica Wi-Fi** o **Ethernet**) y anotá la **Dirección IPv4**, por ejemplo `192.168.1.61`.
Ignorá las IP de adaptadores virtuales (WSL, Docker, VirtualBox Host-Only).

> En el resto de esta guía, `IP_DE_TU_PC` es esa dirección. **No uses la IP del ejemplo: usá la tuya.**

---

## 4. Encender la máquina virtual y comprobar que llega al servidor

1. En VirtualBox, seleccioná la VM y apretá **Iniciar**. Esperá a ver `debian-cliente login:`.
2. Usuario: `jugador`, y su contraseña (no se ve nada mientras la escribís, es normal).
3. Ejecutá estos comandos, **todos para la misma captura**:
   ```sh
   head -3 /etc/os-release
   java -version
   ip -4 addr
   ls
   ```
   - `ls` debe mostrar `cliente.jar` y `cliente.sh`.
   - `java -version` debe mostrar OpenJDK.

> ### 📸 CAPTURA 2: la VM
> La ventana de la VM con la salida de esos comandos (se ve Debian, Java y la IP de la VM).

4. Probá la conexión con el servidor (reemplazá `IP_DE_TU_PC`):
   ```sh
   bash -c '</dev/tcp/IP_DE_TU_PC/5555' && echo ABIERTO
   ```

> ### 📸 CAPTURA 3: conexión VM → servidor
> La línea `ABIERTO` en la VM.

Si no dice `ABIERTO`, mirá la sección **Problemas frecuentes** al final.

---

## 5. Jugar: VM contra PC

Vas a necesitar dos ventanas visibles a la vez: la de la VM y una terminal de la PC.

1. **En la VM** (Jugador 1):
   ```sh
   sh cliente.sh IP_DE_TU_PC 5555
   ```
   Escribí el nickname `vm` y Enter. Va a aparecer *Sala de espera*.
2. **En la PC**, abrí **otro PowerShell** en la carpeta del proyecto (Jugador 2):
   ```powershell
   .\cliente.bat localhost 5555
   ```
   Escribí el nickname `pc` y Enter. Si no existe `cliente.jar` en la carpeta, ejecutá primero `.\compilar.bat`.
3. Los dos clientes entran en la fase de **despliegue de la flota**. En cada uno escribí `auto` para ubicar los barcos al azar.
4. Empieza la partida. El que tenga el turno escribe una coordenada (ejemplo: `B5`, `J10`) y Enter.
   - `X` es impacto, `O` es agua. Se muestran el tablero propio a la izquierda y el radar del rival a la derecha.
   - Probá el chat: `/chat hola` desde un lado (le llega al otro).
5. Cuando haya varios disparos hechos, poné las dos ventanas **una al lado de la otra** (`Win + ←` y `Win + →`).

> ### 📸 CAPTURA 4: partida en curso
> Las dos ventanas (VM y PC) juntas, con los tableros y algunos `X` y `O` visibles. Si se alcanza, que se vea también el mensaje de chat.

6. Seguí jugando **hasta el final**: gana el primero que hunda los 5 barcos del rival (hay que acertar 17 casillas). Puede tardar unos 10 minutos.
   - Truco para no repetir coordenadas: recorrelas en orden (`A1`, `B1`, `C1`…).

> ### 📸 CAPTURA 5: fin de la partida
> Las dos ventanas con el cartel de **¡VICTORIA!** en una y **DERROTA** en la otra.

Los clientes se cierran solos al terminar la partida.

---

## 6. Capturar el registro del servidor

En PowerShell, en la carpeta del proyecto:
```powershell
docker compose logs
docker compose exec servidor cat /app/data/historial.txt
```
En los logs tienen que verse las líneas `[CONEXION]`, `[LOGIN]`, `[PARTIDA]` y `[FIN]`, y el historial debe mostrar la partida con el ganador.

> ### 📸 CAPTURA 6: registro del servidor
> Los logs y el contenido de `historial.txt`.

---

## 7. Apagar todo

- En la VM: `sudo poweroff`.
- En la PC (opcional): `docker compose down`. El historial queda guardado en un volumen de Docker.

---

## Resumen de capturas

| # | Qué muestra | Dónde |
|---|---|---|
| 1 | Servidor corriendo en Docker (`ps` + `logs`) | PC |
| 2 | Debian, Java e IP de la VM | VM |
| 3 | `ABIERTO`: la VM llega al servidor | VM |
| 4 | Partida en curso, VM y PC juntas | VM + PC |
| 5 | Fin de partida (victoria / derrota) | VM + PC |
| 6 | Logs del servidor e `historial.txt` | PC |

---

## Problemas frecuentes

| Qué pasa | Causa probable | Qué hacer |
|---|---|---|
| `docker compose` dice que no encuentra el daemon / no conecta | Docker Desktop no terminó de iniciar | Esperar a *Engine running* y repetir |
| No dice `ABIERTO` y el comando **se queda colgado** | Firewall de Windows | PowerShell **como administrador**: `New-NetFirewallRule -DisplayName "Batalla Naval 5555" -Direction Inbound -Protocol TCP -LocalPort 5555 -Action Allow` |
| `Conexión rehusada` | Servidor apagado, o IP equivocada | `docker compose ps` y revisar la IP con `ipconfig` |
| `La red es inaccesible` | IP mal escrita | Revisar que no falte ni sobre ningún número |
| `Conexión rechazada por IP:5555` al abrir el cliente | Servidor no levantado | Repetir el paso 2 |
| `Sin respuesta de IP:5555` | Firewall, o IP incorrecta | Igual que arriba |
| El cliente de la PC dice que no encuentra `java` | Falta instalar Java | Ver el paso 0 |
| En la PC se ven símbolos raros (`←[38;5;51m`) | Consola vieja sin colores | Usar **Windows Terminal** o PowerShell moderno |
| VirtualBox no arranca la VM o va muy lenta | Choque con Hyper-V/WSL2 (lo usa Docker Desktop) | Suele funcionar igual, más lento; reiniciar la PC ayuda |
| `Ese nickname ya está en uso` | Los dos jugadores eligieron el mismo | Usar nicknames distintos (`vm` y `pc`) |
| La VM pide una contraseña que no recordás | | La contraseña del usuario `jugador` está en el paso 0 |
