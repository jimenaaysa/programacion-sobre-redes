public class MainCliente {

    public static void main(String[] args) {
        ClienteUDP c = new ClienteUDP("localhost", 9876);
        c.iniciar();
    }
}
