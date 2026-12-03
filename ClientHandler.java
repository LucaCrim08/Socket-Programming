import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Thread dedicato alla singola connessione TCP di un client.
 * Legge i comandi testuali, verifica l'autenticazione e invia le risposte.
 */
class ClientHandler implements Runnable {
    private Socket socket;
    private String username;
    private boolean autenticato;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.username = null;
        this.autenticato = false;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)
        ) {
            System.out.println("[CONNESSIONE] Client da " + socket.getInetAddress().getHostAddress());

            String comando;
            // Legge i comandi inviati dal client riga per riga
            while ((comando = in.readLine()) != null) {
                String risposta = processaComando(comando);
                out.println(risposta);

                // Per le risposte multiriga aggiunge il terminatore "END"
                if (comando.equals("VISUALIZZA") || comando.equals("LISTA")) {
                    out.println("END");
                }

                if (comando.equals("QUIT")) {
                    break;
                }
            }

            System.out.println("[DISCONNESSIONE] " + (username != null ? username : "Client non autenticato") + " disconnesso");

        } catch (IOException e) {
            System.err.println("[ERRORE] Gestione client: " + e.getMessage());
        }
    }

    // Interpreta il comando ricevuto secondo il protocollo definito
    private String processaComando(String comando) {
        String[] parti = comando.split(" ", 3);
        String azione = parti[0];

        if (azione.equals("AUTH")) {
            if (parti.length < 3) return "AUTH_FAIL Formato: AUTH username password";
            return handleAuth(parti[1], parti[2]);
        }

        // Blocca qualsiasi operazione se l'utente non ha prima fatto login
        if (!autenticato) {
            return "ERROR Autenticazione richiesta";
        }

        switch (azione) {
            case "VISUALIZZA":
                System.out.println("[VISUALIZZA] Mappa inviata a " + username);
                return PrenotazioneServer.getMappaPosti(username);

            case "PRENOTA":
                if (parti.length < 3) return "PRENOTA_FAIL Formato: PRENOTA fila posto";
                return handlePrenota(parti[1], parti[2]);

            case "CANCELLA":
                if (parti.length < 3) return "CANCELLA_FAIL Formato: CANCELLA fila posto";
                return handleCancella(parti[1], parti[2]);

            case "LISTA":
                return PrenotazioneServer.getListaPrenotazioni(username);

            case "QUIT":
                return "BYE Arrivederci";

            default:
                return "ERROR Comando non riconosciuto";
        }
    }

    private String handleAuth(String user, String password) {
        if (PrenotazioneServer.getAuthManager().autentica(user, password)) {
            this.username = user;
            this.autenticato = true;
            System.out.println("[AUTH] Login riuscito: " + user);
            return "AUTH_OK Benvenuto " + user;
        } else {
            System.out.println("[AUTH] Login fallito: " + user);
            return "AUTH_FAIL Credenziali non valide";
        }
    }

    private String handlePrenota(String filaStr, String postoStr) {
        try {
            int fila = Integer.parseInt(filaStr);
            if (postoStr.length() != 1) return "PRENOTA_FAIL Posto deve essere una lettera A-D";
            char posto = postoStr.toUpperCase(Locale.ROOT).charAt(0);
            return PrenotazioneServer.prenotaPosto(fila, posto, username);
        } catch (NumberFormatException e) {
            return "PRENOTA_FAIL Fila deve essere un numero";
        }
    }

    private String handleCancella(String filaStr, String postoStr) {
        try {
            int fila = Integer.parseInt(filaStr);
            if (postoStr.length() != 1) return "CANCELLA_FAIL Posto deve essere una lettera A-D";
            char posto = postoStr.toUpperCase(Locale.ROOT).charAt(0);
            return PrenotazioneServer.cancellaPosto(fila, posto, username);
        } catch (NumberFormatException e) {
            return "CANCELLA_FAIL Fila deve essere un numero";
        }
    }
}
