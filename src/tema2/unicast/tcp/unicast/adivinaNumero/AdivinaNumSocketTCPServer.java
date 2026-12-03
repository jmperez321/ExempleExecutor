package tema2.unicast.tcp.unicast.adivinaNumero;

import java.io.IOException;
import java.net.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdivinaNumSocketTCPServer {
    // Puerto en el que escuchará el servidor
    static final int PORT = 9090;
    // Instancia del juego con un número aleatorio inicial entre 1 y 100
    SecretNumTCP numeroSecret = new SecretNumTCP(100);
    // Bandera para controlar cuándo detener el bucle del servidor
    private boolean end = false;

    public void runServer() throws IOException {
        ServerSocket serverSocket = null;
        Socket clientSocket = null;
        try {
            // Abre el socket del servidor y lo vincula al puerto 9090
            serverSocket = new ServerSocket(PORT);

            // Bucle infinito (mientras end sea false) para aceptar múltiples clientes
            while (!end) {
                // BLOQUEANTE: El programa se detiene aquí hasta que un cliente se conecta
                clientSocket = serverSocket.accept();
                System.out.println("Connexió amb: " + clientSocket.getInetAddress());

                // Crea un hilo dedicado para atender a este cliente concreto
                ANumTcpThreadServer th = new ANumTcpThreadServer(clientSocket, numeroSecret);
                // Arranca el hilo (ejecuta su método run() en paralelo) y vuelve rápido al accept()
                th.start();
            }

            // Cierra el socket del servidor si se sale del bucle
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            Logger.getLogger(AdivinaNumSocketTCPServer.class.getName()).log(Level.SEVERE, null, e);
        }
    }

    static void main(String[] args) throws IOException {
        AdivinaNumSocketTCPServer server = new AdivinaNumSocketTCPServer();
        server.runServer();
    }
}