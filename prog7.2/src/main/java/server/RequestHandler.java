package server;

import common.requests.*;
import common.responses.ErrorResponse;
import common.responses.Response;
import java.io.*;
import java.net.Socket;
import java.util.logging.Logger;

/**
 * Модуль обработки запросов от клиента.
 * Каждый клиент обрабатывается в отдельном потоке.
 *
 * @author Ёшин Игорь Львович
 * @version 1.1
 */
public class RequestHandler {

    private static final Logger LOGGER = Logger.getLogger(RequestHandler.class.getName());
    private static final int MAX_PACKET_SIZE = 10 * 1024 * 1024; // 10 MB

    private final Socket clientSocket;
    private final RequestProcessor processor;
    private final ResponseSender responseSender;
    private ObjectInputStream objectInputStream;
    private ObjectOutputStream objectOutputStream;

    public RequestHandler(Socket clientSocket, RequestProcessor processor, ResponseSender responseSender) {
        this.clientSocket = clientSocket;
        this.processor = processor;
        this.responseSender = responseSender;
    }

    public void handle() {
        try {
            // ВАЖНО: порядок создания потоков имеет значение!
            // Сначала создаём ObjectOutputStream, потом ObjectInputStream
            objectOutputStream = new ObjectOutputStream(clientSocket.getOutputStream());
            objectOutputStream.flush();

            objectInputStream = new ObjectInputStream(clientSocket.getInputStream());

            LOGGER.info("Клиент подключён: " + clientSocket.getInetAddress());

            while (!clientSocket.isClosed()) {
                try {
                    // Чтение объекта напрямую (без предварительного чтения длины)
                    Object obj = objectInputStream.readObject();

                    LOGGER.info("Получен объект: " + obj.getClass().getSimpleName());

                    // Обработка запроса
                    Response response = process(obj);

                    // Отправка ответа через ResponseSender
                    responseSender.send(response, objectOutputStream);

                } catch (EOFException e) {
                    LOGGER.info("Клиент отключился: " + clientSocket.getInetAddress());
                    break;
                } catch (ClassNotFoundException e) {
                    LOGGER.warning("Неизвестный класс: " + e.getMessage());
                    responseSender.send(new ErrorResponse("Неизвестный тип запроса"), objectOutputStream);
                } catch (IOException e) {
                    LOGGER.warning("Ошибка ввода-вывода: " + e.getMessage());
                    break;
                }
            }

        } catch (IOException e) {
            LOGGER.warning("Ошибка инициализации потоков: " + e.getMessage());
        } finally {
            close();
        }
    }

    private Response process(Object obj) {
        if (obj instanceof RegisterRequest) {
            RegisterRequest req = (RegisterRequest) obj;
            return processor.processRegister(req);
        } else if (obj instanceof LoginRequest) {
            LoginRequest req = (LoginRequest) obj;
            return processor.processLogin(req);
        } else if (obj instanceof AuthenticatedRequest) {
            AuthenticatedRequest authReq = (AuthenticatedRequest) obj;
            return processor.processRequest(authReq.getRequest(), authReq.getLogin(), authReq.getPassword());
        } else if (obj instanceof Request) {
            // Если пришёл обычный запрос без авторизации (не должно случаться)
            return new ErrorResponse("Требуется авторизация. Сначала выполните login");
        } else {
            return new ErrorResponse("Неверный формат запроса: " + obj.getClass().getSimpleName());
        }
    }

    private void close() {
        try {
            if (objectInputStream != null) {
                objectInputStream.close();
            }
        } catch (IOException e) {
            LOGGER.warning("Ошибка закрытия input stream: " + e.getMessage());
        }

        try {
            if (objectOutputStream != null) {
                objectOutputStream.close();
            }
        } catch (IOException e) {
            LOGGER.warning("Ошибка закрытия output stream: " + e.getMessage());
        }

        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException e) {
            LOGGER.warning("Ошибка закрытия сокета: " + e.getMessage());
        }
    }
}