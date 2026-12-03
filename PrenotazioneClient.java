import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Applicazione Client: si connette al server via Socket TCP, gestisce il login
 * e mostra un menu interattivo da console per inviare comandi.
 */
public class PrenotazioneClient {
    private static final String HOST = "localhost";
    private static final int PORTA = 8888;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Scanner scanner;
    private String username;

    public static void main(String[] args) {
        new PrenotazioneClient().start();
    }

    public void start() {
        System.out.println("=== SISTEMA PRENOTAZIONE AEREO ===");

        try {
            socket = new Socket(HOST, PORTA);
            socket.setSoTimeout(30_000); // Timeout di 30 secondi sulle letture
            out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            scanner = new Scanner(System.in);

            System.out.println("Connessione al server riuscita!\n");

            if (!login()) {
                System.out.println("Autenticazione fallita. Disconnessione...");
                return;
            }

            menuPrincipale();

            // Chiusura pulita della sessione
            out.println("QUIT");
            in.readLine(); // Legge "BYE Arrivederci"
            System.out.println("\nGrazie per aver utilizzato il servizio!");

        } catch (NoSuchElementException e) {
            System.out.println("Fine dell'input da tastiera");
        } catch (IOException e) {
            System.err.println("Errore connessione: " + e.getMessage());
        } finally {
            if (socket != null) try { socket.close(); } catch (IOException ignored) {}
            if (scanner != null) scanner.close();
        }
    }

    private boolean login() {
        System.out.println("--- LOGIN ---");
        System.out.print("Username: ");
        username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        out.println("AUTH " + username + " " + password);

        try {
            String risposta = in.readLine();
            if (risposta != null && risposta.startsWith("AUTH_OK")) {
                System.out.println("✓ Login effettuato con successo!\n");
                return true;
            } else {
                String motivo = (risposta != null && risposta.length() > 10) ? risposta.substring("AUTH_FAIL ".length()) : "Errore sconosciuto";
                System.out.println("✗ Login fallito: " + motivo);
                return false;
            }
        } catch (IOException e) {
            System.err.println("Errore durante login: " + e.getMessage());
            return false;
        }
    }

    private void menuPrincipale() {
        while (true) {
            System.out.println("\n--- MENU PRINCIPALE ---");
            System.out.println("1. Visualizza mappa posti");
            System.out.println("2. Prenota posto");
            System.out.println("3. Cancella prenotazione");
            System.out.println("4. Le mie prenotazioni");
            System.out.println("5. Esci");
            System.out.print("\nScelta > ");

            String scelta = scanner.nextLine();

            switch (scelta) {
                case "1": visualizzaMappa(); break;
                case "2": prenotaPosto(); break;
                case "3": cancellaPrenotazione(); break;
                case "4": visualizzaPrenotazioni(); break;
                case "5": System.out.println("\nDisconnessione in corso..."); return;
                default:  System.out.println("✗ Scelta non valida");
            }
        }
    }

    private void visualizzaMappa() {
        try {
            out.println("VISUALIZZA");
            System.out.println("\n=== MAPPA POSTI AEREO ===");
            in.readLine(); // Scarta l'intestazione "MAPPA"

            String linea;
            // Legge tutte le righe della mappa finché non incontra "END"
            while ((linea = in.readLine()) != null && !linea.equals("END")) {
                System.out.println(linea);
            }
        } catch (IOException e) {
            System.err.println("Errore visualizzazione mappa: " + e.getMessage());
        }
    }

    private void prenotaPosto() {
        System.out.println("\n--- PRENOTA POSTO ---");
        System.out.print("Fila (1-6): ");
        String fila = scanner.nextLine();
        System.out.print("Posto (A-D): ");
        String posto = scanner.nextLine().toUpperCase();

        try {
            out.println("PRENOTA " + fila + " " + posto);
            String risposta = in.readLine();
            if (risposta == null) throw new EOFException("Server disconnesso");

            if (risposta.startsWith("PRENOTA_OK")) {
                System.out.println("\n✓ Prenotazione confermata! Posto: " + risposta.substring("PRENOTA_OK ".length()));
            } else {
                System.out.println("\n✗ Errore: " + risposta.substring("PRENOTA_FAIL ".length()));
            }
        } catch (IOException e) {
            System.err.println("Errore prenotazione: " + e.getMessage());
        }
    }

    private void cancellaPrenotazione() {
        System.out.println("\n--- CANCELLA PRENOTAZIONE ---");
        System.out.print("Fila (1-6): ");
        String fila = scanner.nextLine();
        System.out.print("Posto (A-D): ");
        String posto = scanner.nextLine().toUpperCase();

        try {
            out.println("CANCELLA " + fila + " " + posto);
            String risposta = in.readLine();
            if (risposta == null) throw new EOFException("Server disconnesso");

            if (risposta.startsWith("CANCELLA_OK")) {
                System.out.println("\n✓ Prenotazione cancellata! Posto: " + risposta.substring("CANCELLA_OK ".length()));
            } else {
                System.out.println("\n✗ Errore: " + risposta.substring("CANCELLA_FAIL ".length()));
            }
        } catch (IOException e) {
            System.err.println("Errore cancellazione: " + e.getMessage());
        }
    }

    private void visualizzaPrenotazioni() {
        try {
            out.println("LISTA");
            System.out.println("\n--- LE TUE PRENOTAZIONI ---");
            in.readLine(); // Scarta l'intestazione "LISTA"

            String linea;
            while ((linea = in.readLine()) != null && !linea.equals("END")) {
                System.out.println(linea);
            }
        } catch (IOException e) {
            System.err.println("Errore visualizzazione prenotazioni: " + e.getMessage());
        }
    }
}
