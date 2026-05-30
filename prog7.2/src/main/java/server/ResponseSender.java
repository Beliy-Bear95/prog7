package server;

import common.responses.Response;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.concurrent.ExecutorService;
import java.util.logging.Logger;

/**
 * Отправка ответов клиентам через Fixed thread pool.
 *
 * @author Ёшин Игорь Львович
 * @version 1.0
 */
public class ResponseSender {

    private static final Logger LOGGER = Logger.getLogger(ResponseSender.class.getName());

    private final ExecutorService sendPool;

    public ResponseSender(ExecutorService sendPool) {
        this.sendPool = sendPool;
    }

    public void send(Response response, ObjectOutputStream outputStream) {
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
}