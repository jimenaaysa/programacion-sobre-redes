import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class ClienteUDP {

    private String host;
    private int port;

    public ClienteUDP(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void iniciar() {
        try {
            DatagramSocket socket = new DatagramSocket();
            InetAddress direccion = InetAddress.getByName(host);
            Scanner teclado = new Scanner(System.in);

            String texto;
            do {
                System.out.print("Mensaje: ");
                texto = teclado.nextLine();

                byte[] datos = texto.getBytes();
                DatagramPacket paquete = new DatagramPacket(datos, datos.length, direccion, port);
                socket.send(paquete);

            } while (!texto.trim().equalsIgnoreCase("Finalizado"));

            System.out.println("Cliente cerrado");
            socket.close();
            teclado.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
