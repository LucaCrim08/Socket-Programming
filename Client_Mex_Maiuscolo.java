import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class Client_Mex_Maiuscolo {

	private static final String DEST_IP = "127.0.0.1";
    	private static final int DEST_PORT = 2001;

	public static void main(String[] args) throws IOException 
	{	
		//Creo un socket Datagram che si associa a una qualsiasi porta disponibile in localhost e creo la scanner.
		DatagramSocket socket = new DatagramSocket();
		Scanner in = new Scanner(System.in);

		//Create Datagram packet and send
		System.out.println("Inserisci un messaggio:");
		String message = in.nextLine();
		System.out.println("Sto inviando il messaggio verso la porta: " + DEST_PORT);
		InetAddress destIpAddr = InetAddress.getByName(DEST_IP);
		DatagramPacket sendPacket = new DatagramPacket(message.getBytes(), message.length(), destIpAddr, DEST_PORT);
		socket.send(sendPacket);
		System.out.println("Messaggio inviato al server: " + message);
		
		//Close the socket
		socket.close();
	}

}
