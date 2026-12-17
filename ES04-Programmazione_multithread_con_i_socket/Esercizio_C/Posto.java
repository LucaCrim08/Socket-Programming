/**
 * Rappresenta un singolo posto dell'aereo.
 * I metodi sono 'synchronized' per evitare che due utenti prenotino lo stesso posto contemporaneamente.
 */
public class Posto {
    private int fila;
    private char lettera;
    private boolean prenotato;
    private String usernamePrenotazione;

    public Posto(int fila, char lettera) {
        this.fila = fila;
        this.lettera = lettera;
        this.prenotato = false;
        this.usernamePrenotazione = null;
    }

    // Controllo e assegnazione sono atomici (indivisibili)
    public synchronized boolean prenota(String username) {
        if (prenotato) {
            return false; // Già occupato
        }
        this.prenotato = true;
        this.usernamePrenotazione = username;
        return true;
    }

    // Permette la cancellazione solo a chi ha effettuato la prenotazione
    public synchronized boolean cancella(String username) {
        if (!prenotato || !usernamePrenotazione.equals(username)) {
            return false;
        }
        this.prenotato = false;
        this.usernamePrenotazione = null;
        return true;
    }

    public synchronized boolean isPrenotato() {
        return prenotato;
    }

    public synchronized String getUsernamePrenotazione() {
        return usernamePrenotazione;
    }

    public int getFila() {
        return fila;
    }

    public char getLettera() {
        return lettera;
    }

    public String getCodice() {
        return fila + "" + lettera;
    }

    @Override
    public synchronized String toString() {
        if (prenotato) {
            return "[X:" + usernamePrenotazione + "]";
        }
        return "[ ]";
    }
}
