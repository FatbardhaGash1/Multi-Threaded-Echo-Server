import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MultiThreadedEchoServer {

    public static void main(String[] args) {

        int port = args.length > 0
                ? Integer.parseInt(args[0])
                : 5003;

        int poolSize = args.length > 1
                ? Integer.parseInt(args[1])
                : 20;

        if (poolSize < 1) {
            System.err.println("Pool size must be at least 1.");
            return;
        }

        ExecutorService pool =
                Executors.newFixedThreadPool(poolSize);

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down worker threads...");
                pool.shutdown();
            }));

            System.out.println(
                "Multi-threaded Echo Server listening on port " + port
            );

            System.out.println("Worker threads: " + poolSize);

            while (true) {
                Socket clientSocket = serverSocket.accept();

                System.out.println(
                    "Client connected: "
                    + clientSocket.getRemoteSocketAddress()
                );

                pool.submit(new ClientHandler(clientSocket));
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
}