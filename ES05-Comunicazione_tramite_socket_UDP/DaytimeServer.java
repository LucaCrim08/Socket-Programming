import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
/** Daytime: utilizziamo la porta 1313 invece della porta standard 13. */
public class DaytimeServer {
    // Prende come input i parametri della console scritti dall'utente e avvia la classe.
    public static void main(String[] args) throws Exception {
        // Controllo se l'utente a passato un numero di porta nella riga di comando e se lo ha fatto lo converto in intero, altrimenti il programma usera la porta di default: 1313
	int port = args.length > 0 ? Integer.parseInt(args[0]) : 1313;
        // Apro una porta UDP e metto il server in ascolto. Il try garantisce che il socket venga chiuso correttamente se il programma genera un errore.
        try (DatagramSocket socket = new DatagramSocket(port)) {
            System.out.println("PRONTO " + port);
	    // Creo un array di 1024 byte che usero' come "contenitore" per i dati in arrivo dall'utente.
            byte[] buffer = new byte[1024];
	    // Il server deve tenere traccia del numero di volte che ogni client (identificato dallindirizzo IP) che si connette.
	    Map <String, Integer> conteggi = new HashMap<>();
	    String ip = request.getAddress().getHostAddress();
	    // Il server deve restare attivo continuamente per servire piu' client uno dopo l'altro.
            while (true) {
	        // Preparo il pacchetto vuoto che ospitera' i dati in arrivo dal Client.
                DatagramPacket request = new DatagramPacket(buffer, buffer.length);
                // Il programma deve fermarsi e aspettare finche' un client non invia un datagramma UDP a quella porta che fungera' da richiesta.
                socket.receive(request);
                // Creo l'array data con dentro la stringa contenente l'ora attuale UTC e aggiungo i caratteri di fine riga standard di rete (/r/n).
		// poi trasformo la stringa in un array di byte per farli viaggiare sulla rete.
                byte[] data = (Instant.now().toString() + "\r\n").getBytes(StandardCharsets.US_ASCII);
                // Impacchetto i byte dell'orario e li spedisco al mittente. Successivamente, il ciclo ricomincia e torna in attesa su socket.receive().
                socket.send(new DatagramPacket(data, data.length, request.getSocketAddress() /**Estraggo dal pacchetto ricevuto l'indirizzo IP e la porta del client che ha fatto la richiesta.*/));
            }
        }
    }
}
