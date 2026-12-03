package tema2.unicast.tcp.unicast.adivinaNumero;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.*;
import java.util.Scanner;

public class AdivinaNumSocketTCPClient {
    // Scanner para leer los intentos del usuario desde la consola
    Scanner sc = new Scanner(System.in);

    public void connect(String address, int port) throws IOException {
        String serverData;
        String request;
        boolean continueConnected = true;

        Socket socket;
        BufferedReader in;
        PrintStream out;
        try {
            // Inicia la conexión TCP (three-way handshake) contra la IP y puerto del servidor
            socket = new Socket(InetAddress.getByName(address), port);
            // Flujo para recibir las respuestas del servidor
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            // Flujo para enviar nuestros números al servidor
            out = new PrintStream(socket.getOutputStream());

            while (continueConnected) {
                // 1. BLOQUEANTE: Espera a recibir la bienvenida o la pista del servidor
                serverData = in.readLine();
                System.out.println("servidor$ " + serverData);

                // 2. Evalúa si el servidor ha respondido "Correcte" para terminar la partida
                continueConnected = mustContinue(serverData);

                // 3. Si aún no hemos acertado, pide otro número y lo envía
                if (continueConnected) {
                    request = getRequest();
                    // Envía el número con salto de línea para que el servidor lo lea con readLine()
                    out.println(request);
                    // Asegura que el dato salga por red de inmediato
                    out.flush();
                    System.out.println("waiting...");
                }
            }
            // Cierra el socket; esto envía una señal de fin de flujo (null) al readLine() del servidor
            socket.close();
        } catch (UnknownHostException ex) {
            System.out.printf("Error de connexió. No existeix el host, %s", ex);
        } catch (IOException ex) {
            System.out.printf("Error de connexió indefinit, %s", ex);
        }
    }

    private String getRequest() {
        System.out.print("$ ");
        // BLOQUEANTE: Espera un entero por teclado y lo convierte a String para enviarlo
        return String.valueOf(sc.nextInt());
    }

    private boolean mustContinue(String request) {
        // Si el servidor dice "Correcte", devuelve false para salir del bucle while
        if (request.equals("Correcte")) return false;
        else return true;
    }

    public static void main(String[] args) throws IOException {
        AdivinaNumSocketTCPClient anstcp = new AdivinaNumSocketTCPClient();
        anstcp.connect("localhost", 9090);
    }
}