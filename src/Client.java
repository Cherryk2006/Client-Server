import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    private static final String HOST = "localhost";
    private static final int PORT = 8080;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println(in.readLine());

            String input;
            while (true) {
                input = scanner.nextLine();
                out.println(input);

                if (input.equalsIgnoreCase("exit")) {
                    System.out.println("Відключення...");
                    break;
                }

                System.out.println("Сервер: " + in.readLine());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
