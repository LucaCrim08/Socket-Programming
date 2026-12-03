import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientCalcolatrice {
    public static void main(String[] args) {
        String host = "localhost";
        int porta = 8844;

        try (
            Socket socket = new Socket(host, porta);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Scanner scanner = new Scanner(System.in)
        ) {
            System.out.print("Inserisci l'operazione (es. 10 + 5): ");
            String input = scanner.nextLine();

            // Invio della richiesta al server
            out.println(input);

            // Ricezione della risposta dal server
            String risposta = in.readLine();
            System.out.println(risposta);

        } catch (IOException e) {
            System.err.println("Errore di connessione al server: " + e.getMessage());
        }
    }
}
