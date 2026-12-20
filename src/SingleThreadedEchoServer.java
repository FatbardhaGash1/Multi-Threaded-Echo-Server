import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class SingleThreadedEchoServer {

    public static void main(String[] args) {

        int port = args.length > 0
                ? Integer.parseInt(args[0])
                : 5002;

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println(
                "Single-threaded Echo Server listening on port " + port
            );

            while (true) {
                Socket clientSocket = serverSocket.accept();

                System.out.println(
                    "Client connected: "
                    + clientSocket.getRemoteSocketAddress()
                );

                ClientHandler handler =
                        new ClientHandler(clientSocket);

                handler.run();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}
   