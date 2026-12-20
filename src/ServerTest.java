import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ServerTest {

    public static void main(String[] args) throws Exception {

        int singlePort = args.length > 0
                ? Integer.parseInt(args[0])
                : 5002;

        int multiPort = args.length > 1
                ? Integer.parseInt(args[1])
                : 5003;

        int concurrentClients = args.length > 2
                ? Integer.parseInt(args[2])
                : 10;

        System.out.println("Testing single-threaded server...");
        testEcho(singlePort);
        System.out.println("PASS: echo on port " + singlePort);

        System.out.println("\nTesting multi-threaded server...");
        testEcho(multiPort);
        System.out.println("PASS: echo on port " + multiPort);

        System.out.println(
            "\nTesting concurrent clients on multi-threaded server..."
        );

        testConcurrentClients(multiPort, concurrentClients);

        System.out.println(
            "PASS: " + concurrentClients + " concurrent clients"
        );

        System.out.println("\nAll tests passed.");
    }

    private static void testEcho(int port) throws IOException {

        try (
            Socket socket = new Socket("localhost", port);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(),
                true,
                StandardCharsets.UTF_8
            )
        ) {
            socket.setSoTimeout(5000);

            String message = "Hello from ServerTest";

            out.println(message);

            String response = in.readLine();

            if (!message.equals(response)) {
                throw new IOException(
                    "Expected: " + message + ", received: " + response
                );
            }
        }
    }

    private static void testConcurrentClients(
            int port, int clientCount) throws Exception {

        if (clientCount < 1) {
            throw new IllegalArgumentException(
                "Client count must be at least 1."
            );
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(clientCount);

        try {
            List<Future<?>> tasks = new ArrayList<>();

            for (int i = 1; i <= clientCount; i++) {
                final int clientId = i;

                tasks.add(executor.submit(() -> {
                    String message = "Hello from client " + clientId;

                    try (
                        Socket socket = new Socket("localhost", port);

                        BufferedReader in = new BufferedReader(
                            new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8
                            )
                        );

                        PrintWriter out = new PrintWriter(
                            socket.getOutputStream(),
                            true,
                            StandardCharsets.UTF_8
                        )
                    ) {
                        socket.setSoTimeout(10000);

                        out.println(message);

                        String response = in.readLine();

                        if (!message.equals(response)) {
                            throw new IOException(
                                "Incorrect response from client "
                                + clientId
                            );
                        }

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }));
            }

            for (Future<?> task : tasks) {
                task.get();
            }

        } finally {
            executor.shutdownNow();
        }
    }
}
