import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class EchoClient {

    public static void main(String[] args) {

        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1
                ? Integer.parseInt(args[1])
                : 5003;

        try (
            Socket socket = new Socket(host, port);

            BufferedReader serverInput = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            PrintWriter serverOutput = new PrintWriter(
                socket.getOutputStream(),
                true,
                StandardCharsets.UTF_8
            );

            BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(
                    System.in,
                    StandardCharsets.UTF_8
                )
            )
        ) {
            System.out.println("Connected to server " + host + ":" + port);
            System.out.println("Write a message. Type /quit to exit.");

            String message;

            while ((message = keyboard.readLine()) != null) {

                serverOutput.println(message);

                String response = serverInput.readLine();

                if (response == null) {
                    System.out.println("Server disconnected.");
                    break;
                }

                System.out.println("Server echoed: " + response);

                if (message.equalsIgnoreCase("/quit")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}
