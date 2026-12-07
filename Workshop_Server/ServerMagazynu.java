//JAVA 11
import java.util.concurrent.*;
import java.net.*;
import java.io.*;

class ServerMagazynu {

	private static final int port = 5000;
	private static final Semaphore semafor = new Semaphore(1);
	private static final ExecutorService pula = Executors.newCachedThreadPool();
	
	private static volatile boolean running = true;
	private static ServerSocket serverSocket;

	public static void main(String[] args){
		try(ServerSocket serverSocket = new ServerSocket(port)){
			System.out.println("Server wystartował i oczekuje na klienta...");
			while(true){
				Socket clientSocket = serverSocket.accept();
				pula.submit(() -> handleClient(clientSocket));
			} 
		} catch (Exception e){
			System.out.println("Wystąpił błąd podczas startu serwera: " + e.getMessage());
			pula.shutdown();
			system.exit(1);
		}

	private static void handleClient(Socket clientSocket){
		try (
			BufferReader in = new BufferReader( new InputStreamReader(clientSocket.getInputStream()));
			PrintWriter out = new PrintWriter(clientSocket.getOutputStream, true);
		) catch (IOException e) {
			System.out.println("Błąd obsługi klienta: " + e.getMessage());
		}
	}
}
