
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

public class PerformanceTest {

    private static final String CSV_HEADER =
        "server,clients,messages_per_client,total_messages,"
        + "total_time_ms,average_latency_ms,messages_per_second";

    public static void main(String[] args) throws Exception {

        int singlePort = args.length > 0
                ? Integer.parseInt(args[0])
                : 5002;

        int multiPort = args.length > 1
                ? Integer.parseInt(args[1])
                : 5003;

        int clients = args.length > 2
                ? Integer.parseInt(args[2])
                : 20;

        int messagesPerClient = args.length > 3
                ? Integer.parseInt(args[3])
                : 50;

        if (clients < 1 || messagesPerClient < 1) {
            throw new IllegalArgumentException(
                "Clients and messages must be at least 1."
            );
        }

        System.out.println("Starting performance tests...");

        runBenchmark(
            "Single-threaded",
            singlePort,
            clients,
            messagesPerClient
        );

        runBenchmark(
            "Multi-threaded",
            multiPort,
            clients,
            messagesPerClient
        );

        System.out.println("\nPerformance tests completed.");
        System.out.println(
            "Results saved to results/performance_results.csv"
        );
    }

    private static void runBenchmark(
            String serverName,
            int port,
            int clients,
            int messagesPerClient) throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(clients);

        AtomicLong totalLatencyNanos = new AtomicLong();

        int totalMessages = clients * messagesPerClient;

        long startTime = System.nanoTime();

        try {
            List<Future<?>> tasks = new ArrayList<>();

            for (int i = 0; i < clients; i++) {
                tasks.add(executor.submit(() -> {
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
                        socket.setSoTimeout(30000);

                        for (int j = 0; j < messagesPerClient; j++) {
                            String message =
                                "Performance message " + j;

                            long messageStart = System.nanoTime();

                            out.println(message);

                            String response = in.readLine();

                            long messageEnd = System.nanoTime();

                            if (!message.equals(response)) {
                                throw new IOException(
                                    "Incorrect echo response."
                                );
                            }

                            totalLatencyNanos.addAndGet(
                                messageEnd - messageStart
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

        long endTime = System.nanoTime();

        double totalTimeMs =
                (endTime - startTime) / 1_000_000.0;

        double averageLatencyMs =
                totalLatencyNanos.get()
                / (double) totalMessages / 1_000_000.0;

        double messagesPerSecond =
                totalMessages / (totalTimeMs / 1000.0);

        System.out.println("\n" + serverName + " results:");
        System.out.println("Clients: " + clients);
        System.out.println("Messages: " + totalMessages);
        System.out.printf("Total time: %.2f ms%n", totalTimeMs);
        System.out.printf(
            "Average latency: %.4f ms%n",
            averageLatencyMs
        );
        System.out.printf(
            "Messages per second: %.2f%n",
            messagesPerSecond
        );

        saveResult(
            serverName,
            clients,
            messagesPerClient,
            totalMessages,
            totalTimeMs,
            averageLatencyMs,
            messagesPerSecond
        );
    }

    private static void saveResult(
            String serverName,
            int clients,
            int messagesPerClient,
            int totalMessages,
            double totalTimeMs,
            double averageLatencyMs,
            double messagesPerSecond) throws IOException {

        Path directory = Paths.get("results");
        Files.createDirectories(directory);

        Path file = directory.resolve("performance_results.csv");

        if (Files.notExists(file) || Files.size(file) == 0) {
            Files.write(
                file,
                (CSV_HEADER + System.lineSeparator())
                    .getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );
        }

        String row = String.format(
            java.util.Locale.US,
            "%s,%d,%d,%d,%.2f,%.4f,%.2f%n",
            serverName,
            clients,
            messagesPerClient,
            totalMessages,
            totalTimeMs,
            averageLatencyMs,
            messagesPerSecond
        );

        Files.write(
            file,
            row.getBytes(StandardCharsets.UTF_8),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }
}
