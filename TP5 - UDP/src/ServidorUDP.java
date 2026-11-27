import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class ServidorUDP {

    private int port;

    public ServidorUDP(int port) {
        this.port = port;
    }

    public void iniciar() {
        try {
            DatagramSocket socket = new DatagramSocket(port);
            System.out.println("Servidor esperando mensajes en el puerto " + port);

            byte[] buffer = new byte[1024];
            boolean seguir = true;

            while (seguir) {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);

                String msg = new String(paquete.getData(), 0, paquete.getLength());
                String ip = paquete.getAddress().getHostAddress();
                int puertoCliente = paquete.getPort();

                System.out.println("De " + ip + ":" + puertoCliente + " -> " + msg);

                if (msg.trim().equalsIgnoreCase("Finalizado")) {
                    System.out.println("Llegó al final, se cierra el servidor");
                    seguir = false;
                }
            }

            socket.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
