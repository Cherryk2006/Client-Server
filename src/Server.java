import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private static final int PORT = 8080;

    private static AtomicInteger clientCounter = new AtomicInteger(1);

    private static Map<String, ClientInfo> activeClients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("[SERVER] Server started on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket clientSocket = serverSocket.accept();
                String clientName = "client-" + clientCounter.getAndIncrement();
                LocalDateTime connectTime = LocalDateTime.now();

                ClientInfo clientInfo = new ClientInfo(clientName, connectTime, clientSocket);
                activeClients.put(clientName, clientInfo);

                System.out.println("[SERVER] " + clientName + " успішно підключився");

                new Thread(new ClientHandler(clientInfo)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class ClientInfo {
        String name;
        LocalDateTime connectedAt;
        Socket socket;

        public ClientInfo(String name, LocalDateTime connectedAt, Socket socket) {
            this.name = name;
            this.connectedAt = connectedAt;
            this.socket = socket;
        }
    }

    static class ClientHandler implements Runnable {

        private ClientInfo clientInfo;

        public ClientHandler(ClientInfo clientInfo) {
            this.clientInfo = clientInfo;
        }

        @Override
        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(clientInfo.socket.getInputStream()));
                PrintWriter out = new PrintWriter(clientInfo.socket.getOutputStream(), true);

                out.println("Ви підключені як " + clientInfo.name);

                String message;
                while ((message = in.readLine()) != null) {

                    if (message.equalsIgnoreCase("exit")) {
                        out.println("Ви відключені.");
                        break;
                    }

                    out.println("Команда отримана: " + message);
                }

            } catch (IOException e) {
            } finally {
                activeClients.remove(clientInfo.name);
                System.out.println("[SERVER] " + clientInfo.name + " відключився");
                try {
                    clientInfo.socket.close();
                } catch (IOException e) {}
            }
        }
    }
}
