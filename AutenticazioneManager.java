import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Gestisce le credenziali degli utenti in modo thread-safe tramite ConcurrentHashMap.
 */
public class AutenticazioneManager {
    private final ConcurrentMap<String, String> credenziali;

    public AutenticazioneManager() {
        credenziali = new ConcurrentHashMap<>();
        // Utenti predefiniti per i test
        credenziali.put("mario", "mario123");
        credenziali.put("luigi", "luigi123");
        credenziali.put("anna", "anna123");
        credenziali.put("admin", "admin");
    }

    // Verifica se username e password corrispondono
    public boolean autentica(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        String passwordCorretta = credenziali.get(username);
        return password.equals(passwordCorretta);
    }

    // Registra un nuovo utente solo se lo username non esiste già
    public boolean registra(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        return credenziali.putIfAbsent(username, password) == null;
    }

    public int getNumeroUtenti() {
        return credenziali.size();
    }
}
