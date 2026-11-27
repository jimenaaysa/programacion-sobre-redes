public class MainServidor {

    public static void main(String[] args) {
        ServidorUDP s = new ServidorUDP(9876);
        s.iniciar();
    }
}
