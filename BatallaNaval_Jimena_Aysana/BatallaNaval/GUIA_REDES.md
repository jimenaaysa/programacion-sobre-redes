# Parte de REDES: servidor en Docker + cliente en una VM Debian

```
   PC principal (Windows / Linux / macOS)                 VM Debian 13 (VirtualBox, red en modo puente)
  ┌───────────────────────────────────────┐              ┌──────────────────────────────────────┐
  │ Docker: contenedor "servidor"  :5555  │◄────────────►│ OpenJDK 21  +  cliente.jar           │
  │ Cliente 2 (java -jar cliente.jar)     │  TCP / LAN   │ Cliente 1                            │
  └───────────────────────────────────────┘              └──────────────────────────────────────┘
          IP de ejemplo: 192.168.0.20                            IP de ejemplo: 192.168.0.35
```

Los valores `192.168.0.20` (PC) y `192.168.0.35` (VM) son ejemplos: reemplazalos por los tuyos.

---

## Paso 1 · Levantar el servidor en Docker (en la PC)

1. Instalá Docker (Docker Desktop en Windows/macOS; en Linux `docker.io` + plugin `docker-compose-v2`) y abrilo.
2. Descomprimí el proyecto, abrí una terminal en la carpeta `BatallaNaval` y ejecutá:

   ```sh
   docker compose up -d --build
   docker compose ps
   docker compose logs -f
   ```

   Tiene que aparecer `[SERVIDOR] Escuchando en el puerto 5555. Esperando jugadores...`
3. Comprobá que el puerto responde en la propia PC:

   ```powershell
   # Windows (PowerShell)
   Test-NetConnection 127.0.0.1 -Port 5555
   ```
   ```sh
   # Linux / macOS
   nc -vz 127.0.0.1 5555
   ```

4. **Averiguá la IP de la PC** en la red local:

   ```powershell
   ipconfig          # Windows: "Dirección IPv4" del adaptador Wi-Fi o Ethernet que usás
   ```
   ```sh
   ip -4 addr        # Linux   (en macOS: ifconfig)
   ```
   Ignorá las IP de adaptadores virtuales (por ejemplo `172.x.x.x` de Docker/WSL o `192.168.56.x` de VirtualBox Host-Only).

5. **Abrí el puerto en el firewall** para que la VM pueda entrar:

   ```powershell
   # Windows: PowerShell COMO ADMINISTRADOR
   New-NetFirewallRule -DisplayName "Batalla Naval 5555" -Direction Inbound -Protocol TCP -LocalPort 5555 -Action Allow
   ```
   ```sh
   # Linux con ufw
   sudo ufw allow 5555/tcp
   ```

Comandos útiles del servidor: `docker compose logs -f` (ver partidas), `docker compose restart`,
`docker compose down` (apagar; el historial queda en un volumen),
`docker compose exec servidor cat /app/data/historial.txt` (historial de partidas).

---

## Paso 2 · Descargar la ISO de Debian ligero

1. Entrá a <https://www.debian.org/download> y bajá la imagen **netinst** para PC de 64 bits (amd64).
   Al momento de escribir esta guía la estable es **Debian 13 "trixie"**, archivo `debian-13.6.0-amd64-netinst.iso`
   (el número de versión puede cambiar; siempre está la última en
   <https://cdimage.debian.org/debian-cd/current/amd64/iso-cd/>).
2. Es la versión "ligera": la ISO es solo el instalador y el resto se baja de internet durante la instalación,
   así que **la VM necesita salida a internet** (con la red en modo puente la tiene).
3. (Opcional) Verificá la descarga: bajá `SHA512SUMS` y comparalo con
   `certutil -hashfile debian-13.6.0-amd64-netinst.iso SHA512` (Windows) o `sha512sum` (Linux).

---

## Paso 3 · Crear la máquina virtual (VirtualBox)

1. **Nueva** → Nombre `Debian-Cliente`, elegí la ISO descargada. Tipo: *Linux*, versión: *Debian (64-bit)*.
   Marcá **"Skip Unattended Installation"** (así instalás vos y elegís qué se instala).
2. Hardware: **1024 MB** de RAM (alcanza), **1 CPU**.
3. Disco virtual: **8 GB** (reservado dinámicamente).
4. Antes de arrancar: **Configuración → Red → Adaptador 1 → Conectado a: Adaptador puente**
   y elegí la placa que usa tu PC para salir a la red (la Wi-Fi o la Ethernet).
   Así la VM obtiene una IP de tu misma red y puede hablar con la PC.
5. Iniciá la VM.

> Con VMware elegí red *Bridged*; con Hyper-V un *switch externo*; con QEMU/libvirt un `br0`.
> Si VirtualBox va lentísimo en Windows, suele ser el choque con WSL2/Hyper-V: sigue funcionando, solo más lento.

---

## Paso 4 · Instalar Debian (sin escritorio)

En el menú del instalador elegí **Install** (modo texto) y seguí:

| Pantalla | Qué elegir |
|---|---|
| Idioma / país / teclado | Spanish · Argentina · Español latinoamericano |
| Nombre de equipo | `debian-cliente` (dominio vacío) |
| Contraseña de **root** | **Dejala vacía**: se deshabilita root y tu usuario podrá usar `sudo` |
| Usuario | Tu nombre, un usuario (ej. `jugador`) y contraseña |
| Particionado | Guiado · usar todo el disco · todos los archivos en una partición · finalizar y escribir |
| Espejo de paquetes | Argentina → `deb.debian.org` (proxy vacío) |
| Concurso de popularidad | No |
| **Selección de software** | **Desmarcá "Debian desktop environment" y "GNOME"**. Dejá marcados **"SSH server"** y **"standard system utilities"** |
| GRUB | Sí, instalar en `/dev/sda` |

Al terminar reinicia: el instalador expulsa la ISO sola (si no, *Dispositivos → Unidad óptica → quitar disco*).
Iniciá sesión con tu usuario.

---

## Paso 5 · Configurar la VM: red y Java

```sh
ip -4 addr                       # anotá la IP de la VM (ej. 192.168.0.35): tiene que ser de la misma red que la PC
ping -c 3 192.168.0.20           # IP de la PC: debe responder
```

Probá que el puerto del servidor es alcanzable desde la VM (no hace falta instalar nada):

```sh
timeout 3 bash -c '</dev/tcp/192.168.0.20/5555' && echo "PUERTO ABIERTO" || echo "NO LLEGA"
```

Instalá Java. En la instalación de Debian 13 que probamos, `apt install openjdk-17-jdk-headless` dio *"No se ha podido localizar el paquete"*, así que se usa el JDK por defecto (OpenJDK 21), que el enunciado también contempla con `default-jdk`:

```sh
sudo apt update
sudo apt install -y default-jdk-headless     # versión sin librerías gráficas (más liviana)
java -version
javac -version
```

> Si preferís seguir el enunciado al pie de la letra, `sudo apt install default-jdk` es equivalente.
> El proyecto se compila con `--release 17`, así que sus .jar corren en Java 17, 21 o superior.

---

## Paso 6 · Llevar el cliente a la VM

**Opción A — copiar los .jar por SSH (la más rápida).** En la PC, dentro de la carpeta del proyecto:

```sh
./compilar.sh            # Windows: compilar.bat      (genera cliente.jar y servidor.jar)
scp cliente.jar cliente.sh jugador@192.168.0.35:~
```

(`scp` viene incluido en Windows 10/11, Linux y macOS. La primera vez pregunta *yes* y la contraseña del usuario de la VM.)

Si aparece `WARNING: REMOTE HOST IDENTIFICATION HAS CHANGED`, es porque ese puerto se usó antes con otra VM. Se arregla con `ssh-keygen -R "[127.0.0.1]:2222"` y repitiendo el `scp`.

**Opción B — compilar dentro de la VM** (demuestra que la JDK quedó instalada):

```sh
# en la PC
scp BatallaNaval.zip jugador@192.168.0.35:~
# en la VM
sudo apt install -y unzip
unzip BatallaNaval.zip && cd BatallaNaval
sh compilar.sh
```

---

## Paso 7 · Jugar: VM contra PC

1. Servidor ya corriendo en Docker (Paso 1).
2. **En la VM** (Jugador 1):

   ```sh
   sh cliente.sh 192.168.0.20 5555
   ```
3. **En la PC** (Jugador 2), otra terminal:

   ```sh
   ./cliente.sh localhost 5555         # Windows: cliente.bat localhost 5555
   ```
4. Cada uno elige su nickname, despliega la flota (`A1 H`, `D4 V` o `auto`) y se empieza a disparar (`B5`).
   Chat: `/chat hola`. Salir: `/salir`.

**Tip para ver bien los colores:** en vez de usar la ventana de la VM, abrí Windows Terminal en la PC y entrá por SSH
(`ssh jugador@192.168.0.35`), después ejecutá el cliente. La consola gráfica de la VM (`TERM=linux`) solo muestra
16 colores y los aproxima. Si ves signos `?` en lugar de acentos: `export LANG=C.UTF-8` (el `cliente.sh` ya fuerza UTF-8).

---

## Paso 8 · Qué capturar para entregar

- `docker compose ps` y `docker compose logs -f` con la partida en curso (`[CONEXION]`, `[LOGIN]`, `[PARTIDA]`, `[FIN]`).
- `docker compose exec servidor cat /app/data/historial.txt`.
- En la VM: `cat /etc/os-release`, `java -version`, `ip -4 addr`.
- La pantalla de cada cliente durante la partida y al final (victoria / derrota).

---

## Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Conexión rechazada por IP:5555` | El servidor no corre o no publicó el puerto | `docker compose ps`; levantarlo con `docker compose up -d` |
| `Sin respuesta de IP:5555` (tarda 5 s) | Firewall de la PC, IP equivocada o la VM en otra red | Regla de firewall (Paso 1.5), revisar `ipconfig`, adaptador **puente** |
| La VM no recibe IP o no hace ping | Adaptador puente sobre la placa equivocada | Cambiar la placa en Configuración → Red |
| `ping` anda pero el puerto no | Firewall bloqueando solo TCP 5555 | Crear la regla de entrada para TCP 5555 |
| Salen `^[[38;5;...` en pantalla | Consola de Windows antigua sin soporte ANSI | Usar Windows Terminal / PowerShell 7, o jugar por SSH |
| `UnsupportedClassVersionError` | .jar compilado con un JDK más nuevo sin `--release 17` | Recompilar con `compilar.sh` / `compilar.bat` |

### Alternativa si el modo puente no funciona (Wi-Fi con restricciones): red NAT

1. VM → Red → Adaptador 1 → **NAT**.
2. En NAT, la VM suele ver a la PC anfitriona en **`10.0.2.2`**: `sh cliente.sh 10.0.2.2 5555`. Si esa IP responde "Conexión rechazada", usá la **IP de la PC en tu red** (la de `ipconfig`): con NAT la VM también llega a ella.
3. Para copiar archivos por SSH agregá en NAT → Avanzado → *Reenvío de puertos* una regla
   `TCP · host 127.0.0.1:2222 → invitado :22` y usá `scp -P 2222 cliente.jar cliente.sh jugador@127.0.0.1:~`.
