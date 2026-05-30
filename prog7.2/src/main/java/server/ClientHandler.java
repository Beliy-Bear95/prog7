package server;

import common.requests.*;
import common.responses.ErrorResponse;
import common.responses.Response;
import java.io.*;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.logging.Logger;

/**
 * Обработчик подключения клиента.
 * Создаёт новый поток для обработки каждого запроса.
 *
 * @author Ёшин Игорь Львович
 * @version 1.0
 */
public class ClientHandler {

    private static final Logger LOGGER = Logger.getLogger(ClientHandler.class.getName());

    private final Socket clientSocket;
    private final RequestProcessor processor;
    private final ExecutorService sendPool;
    private ObjectInputStream inputStream;
    private ObjectOutputStream outputStream;

    public ClientHandler(Socket clientSocket, RequestProcessor processor, ExecutorService sendPool) {
        this.clientSocket = clientSocket;
        this.processor = processor;
        this.sendPool = sendPool;
    }

    public void handle() {
        try {
            outputStream = new ObjectOutputStream(clientSocket.getOutputStream());
            outputStream.flush();

            inputStream = new ObjectInputStream(clientSocket.getInputStream());

            while (!clientSocket.isClosed()) {
                Object obj = inputStream.readObject();
                LOGGER.info("Received: " + obj.getClass().getSimpleName());

                // СОЗДАНИЕ НОВОГО ПОТОКА для обработки запроса
                Thread processingThread = new Thread(() -> {
                    Response response = process(obj);
                    sendResponse(response);
                });
                processingThread.start();
            }

        } catch (EOFException e) {
            LOGGER.info("Client disconnected: " + clientSocket.getInetAddress());
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.warning("Error handling client: " + e.getMessage());
        } finally {
            close();
        }
    }

    private Response process(Object obj) {
        if (obj instanceof RegisterRequest) {
            return processor.processRegister((RegisterRequest) obj);
        } else if (obj instanceof LoginRequest) {
            return processor.processLogin((LoginRequest) obj);
        } else if (obj instanceof AuthenticatedRequest) {
            AuthenticatedRequest authReq = (AuthenticatedRequest) obj;
            return processor.processRequest(authReq.getRequest(), authReq.getLogin(), authReq.getPassword());
        } else {
            return new ErrorResponse("Invalid request format");
        }
    }

    private void sendResponse(Response response) {
        // Fixed thread pool для отправки ответов
        sendPool.submit(() -> {
            try {
                outputStream.writeObject(response);
                outputStream.flush();
                outputStream.reset();
                LOGGER.fine("Response sent: " + response.getClass().getSimpleName());
            } catch (IOException e) {
                LOGGER.warning("Error sending response: " + e.getMessage());
            }
        });
    }

    private void close() {
        try {
            if (inputStream != null) inputStream.close();
        } catch (IOException e) {}
        try {
            if (outputStream != null) outputStream.close();
        } catch (IOException e) {}
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException e) {}
    }
}