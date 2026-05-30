package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import java.util.logging.Logger;

/**
 * Главный класс сервера.
 * Согласно варианту:
 * - Cached thread pool для чтения запросов
 * - Fixed thread pool для отправки ответов
 *
 * @author Ёшин Игорь Львович
 * @version 2.0
 */
public class Server {

    private static final Logger LOGGER = Logger.getLogger(Server.class.getName());
    private static final int DEFAULT_PORT = 8080;
    private static final int FIXED_POOL_SIZE = 10;

    private final int port;
    private final ExecutorService readPool;      // Cached thread pool для чтения запросов
    private final ExecutorService sendPool;      // Fixed thread pool для отправки ответов

    private final RequestProcessor processor;
    private ServerSocket serverSocket;
    private volatile boolean running;

    public Server(int port) {
        this.port = port;
        this.readPool = Executors.newCachedThreadPool();      // Cached thread pool
        this.sendPool = Executors.newFixedThreadPool(FIXED_POOL_SIZE); // Fixed thread pool
        this.processor = new RequestProcessor();
        this.running = true;
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port. Using default: " + DEFAULT_PORT);
            }
        }

        Server server = new Server(port);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            server.stop();
            server.saveCollection();
        }));

        server.start();
    }

    public void start() {
        printBanner();

        try {
            serverSocket = new ServerSocket(port);
            LOGGER.info("Server started on port " + port);

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    LOGGER.info("New client connected: " + clientSocket.getInetAddress());

                    // Cached thread pool для чтения запросов
                    readPool.submit(() -> {
                        try {
                            ClientHandler clientHandler = new ClientHandler(clientSocket, processor, sendPool);
                            clientHandler.handle();
                        } catch (Exception e) {
                            LOGGER.warning("Error handling client: " + e.getMessage());
                            try {
                                clientSocket.close();
                            } catch (IOException ex) {
                                // ignore
                            }
                        }
                    });

                } catch (IOException e) {
                    if (running) {
                        LOGGER.severe("Error accepting connection: " + e.getMessage());
                    }
                }
            }

        } catch (IOException e) {
            LOGGER.severe("Failed to start server: " + e.getMessage());
        } finally {
            shutdown();
        }
    }

    private void printBanner() {
        System.out.println("TCP СЕРВЕР (многопоточный, с авторизацией)");
        System.out.println("Порт: " + String.format("%-46d", port));
        System.out.println("Read Pool: CachedThreadPool");
        System.out.println("Send Pool: FixedThreadPool (" + FIXED_POOL_SIZE + " потоков)");
        System.out.println("Сервер запущен. Ожидание подключений...\n");
    }

    private void shutdown() {
        running = false;

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            LOGGER.warning("Error closing server socket: " + e.getMessage());
        }

        readPool.shutdown();
        sendPool.shutdown();

        try {
            if (!readPool.awaitTermination(10, TimeUnit.SECONDS)) {
                readPool.shutdownNow();
            }
            if (!sendPool.awaitTermination(10, TimeUnit.SECONDS)) {
                sendPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            readPool.shutdownNow();
            sendPool.shutdownNow();
            Thread.currentThread().interrupt();
        }

        LOGGER.info("Server shutdown complete");
    }

    public void stop() {
        shutdown();
    }

    public void saveCollection() {
        processor.saveCollection();
    }
}