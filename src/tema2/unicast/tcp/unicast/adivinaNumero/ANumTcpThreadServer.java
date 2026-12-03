package tema2.unicast.tcp.unicast.adivinaNumero;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ANumTcpThreadServer extends Thread {
    private Socket clientSocket;      // Socket exclusivo para hablar con este cliente
    private SecretNumTCP numSecret;   // Referencia al objeto que tiene el número y lo comprueba

    public ANumTcpThreadServer(Socket clientSocket, SecretNumTCP num) {
        this.clientSocket = clientSocket;
        this.numSecret = num;
    }

    public void run() {
        boolean farewellMessage = false;
        // Empieza vacío ("") para que la primera vuelta del bucle envíe el saludo inicial
        String clientMessage = "";
        BufferedReader in = null;
        PrintStream out = null;

        try {
            // Canal de entrada: lee texto línea a línea enviado por el cliente
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            // Canal de salida: envía texto hacia el cliente
            out = new PrintStream(clientSocket.getOutputStream());
            System.out.println("Canals d'e/s establerts...");

            do {
                // 1. Procesa lo recibido (saludo si está vacío, o comprobación del número)
                String dataToSend = processData(clientMessage);
                // 2. Envía la respuesta con salto de línea (necesario para el readLine del cliente)
                out.println(dataToSend);
                // 3. Fuerza el vaciado del búfer para que los datos salgan inmediatamente por la red
                out.flush();
                System.out.println("waiting client...");

                // 4. BLOQUEANTE: Espera hasta que el cliente envíe un número o cierre el socket (null)
                clientMessage = in.readLine();
                // 5. Comprueba si el cliente envió la palabra de despedida
                farewellMessage = isFarewellMessage(clientMessage);

                // Repite mientras el cliente siga conectado (!= null) y no haya dicho "bye"
            } while (clientMessage != null && !farewellMessage);
        } catch (IOException ex) {
            Logger.getLogger(ANumTcpThreadServer.class.getName()).log(Level.SEVERE, null, ex);
        }

        // Al salir del bucle, cierra ordenadamente los flujos y el socket del cliente
        closeClient(clientSocket);
    }

    private String processData(String data) {
        // En la primera iteración data vale "", así que devuelve la bienvenida
        if (data.isEmpty()) {
            return "Benvingut! Endevina el número entre 1 i 100:";
        }
        System.out.println("Client$ " + data);

        // Delega en SecretNumTCP para saber si es "Correcte", "Més petit" o "Més gran"
        String resultat = numSecret.comprova(data);

        // Si el jugador acierta, genera un nuevo número secreto para futuras partidas
        if (resultat.equals("Correcte")) {
            numSecret.pensa(100);
        }
        return resultat;
    }

    private boolean isFarewellMessage(String msg) {
        // Usar "bye".equals(msg) evita NullPointerException si msg es null al desconectarse el cliente
        return "bye".equals(msg);
    }

    private void closeClient(Socket clientSocket) {
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                // Cierra el canal de lectura si sigue abierto
                if (!clientSocket.isInputShutdown()) {
                    clientSocket.shutdownInput();
                }
                // Cierra el canal de escritura si sigue abierto
                if (!clientSocket.isOutputShutdown()) {
                    clientSocket.shutdownOutput();
                }
                // Cierra el socket completo y libera el puerto local asociado
                clientSocket.close();
            }
        } catch (IOException ex) {
            Logger.getLogger(ANumTcpThreadServer.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}