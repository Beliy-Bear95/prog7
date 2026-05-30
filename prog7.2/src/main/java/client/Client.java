package client;

import common.requests.*;
import common.responses.*;
import common.models.*;
import utils.InputValidator;

import java.io.*;
import java.net.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * TCP клиент для управления коллекцией продуктов.
 * С поддержкой регистрации, авторизации и выполнения скриптов.
 * При неверном вводе не вылетает, а запрашивает повторный ввод.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class Client {

    private static final Logger LOGGER = Logger.getLogger(Client.class.getName());
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;
    private static final int RECONNECT_DELAY = 3000;
    private static final int MAX_RECONNECT_ATTEMPTS = 5;
    private static final int CONNECTION_TIMEOUT = 5000;

    private final String host;
    private final int port;
    private Socket socket;
    private ObjectOutputStream objectOutputStream;
    private ObjectInputStream objectInputStream;
    private boolean connected;
    private String currentUser;
    private String currentPassword;
    private final BufferedReader consoleReader;

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
        this.connected = false;
        this.currentUser = null;
        this.currentPassword = null;
        this.consoleReader = new BufferedReader(new InputStreamReader(System.in));
    }

    public static void main(String[] args) {
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;

        if (args.length > 0) host = args[0];
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Неверный порт. Используется порт по умолчанию: " + DEFAULT_PORT);
            }
        }

        Client client = new Client(host, port);
        client.start();
    }

    public void start() {
        printBanner();
        connectWithRetry();

        if (!authenticate()) {
            System.err.println("Не удалось авторизоваться. Завершение работы.");
            disconnect();
            return;
        }

        System.out.println("\nДобро пожаловать, " + currentUser + "!");
        System.out.println("Введите 'help' для списка доступных команд\n");

        while (true) {
            try {
                System.out.print("> ");
                String input = consoleReader.readLine();
                if (input == null) break;

                input = input.trim();
                if (input.isEmpty()) continue;

                if (input.equalsIgnoreCase("save")) {
                    System.err.println("Команда save недоступна (данные хранятся в БД)");
                    continue;
                }

                if (input.equalsIgnoreCase("exit")) {
                    System.out.println("Завершение работы клиента...");
                    break;
                }

                if (!ensureConnection()) continue;

                Request request = parseCommand(input);
                if (request != null) {
                    sendRequest(request);
                }

            } catch (IOException e) {
                System.err.println("Ошибка ввода: " + e.getMessage());
            }
        }

        disconnect();
    }

    private void printBanner() {
        System.out.println("TCP КЛИЕНТ (с авторизацией)");
        System.out.println("Сервер: " + String.format("%-46s", host + ":" + port));
    }

    private boolean authenticate() {
        System.out.println("\nАВТОРИЗАЦИЯ");

        while (true) {
            try {
                System.out.print("Выберите действие (1 - вход, 2 - регистрация, 3 - выход): ");
                String choice = consoleReader.readLine();
                if (choice == null) continue;
                choice = choice.trim();

                if (choice.equals("3")) {
                    return false;
                }

                if (choice.equals("1")) {
                    System.out.print("Логин: ");
                    String login = consoleReader.readLine();
                    System.out.print("Пароль: ");
                    String password = consoleReader.readLine();

                    if (login == null || password == null) continue;

                    sendRawRequest(new LoginRequest(login.trim(), password.trim()));
                    Response response = waitForResponse();

                    if (response.isSuccess()) {
                        currentUser = login.trim();
                        currentPassword = password.trim();
                        System.out.println("✓ " + response.getMessage());
                        return true;
                    } else {
                        System.err.println("✗ " + response.getMessage());
                    }

                } else if (choice.equals("2")) {
                    System.out.print("Придумайте логин: ");
                    String login = consoleReader.readLine();
                    System.out.print("Придумайте пароль: ");
                    String password = consoleReader.readLine();
                    System.out.print("Повторите пароль: ");
                    String confirm = consoleReader.readLine();

                    if (login == null || password == null || confirm == null) continue;
                    login = login.trim();
                    password = password.trim();
                    confirm = confirm.trim();

                    if (!password.equals(confirm)) {
                        System.err.println("Пароли не совпадают!");
                        continue;
                    }

                    if (password.length() < 4) {
                        System.err.println("Пароль должен быть не менее 4 символов");
                        continue;
                    }

                    sendRawRequest(new RegisterRequest(login, password));
                    Response response = waitForResponse();
                    System.out.println(response.getMessage());

                } else {
                    System.err.println("Неверный выбор. Введите 1, 2 или 3");
                }

            } catch (IOException e) {
                System.err.println("Ошибка ввода: " + e.getMessage());
            }
        }
    }

    private void sendRawRequest(Request request) {
        try {
            objectOutputStream.writeObject(request);
            objectOutputStream.flush();
            objectOutputStream.reset();
        } catch (IOException e) {
            System.err.println("Ошибка отправки: " + e.getMessage());
            connected = false;
        }
    }

    private Response waitForResponse() {
        try {
            return (Response) objectInputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ErrorResponse("Ошибка получения ответа: " + e.getMessage());
        }
    }

    private boolean ensureConnection() {
        if (connected) return true;
        System.err.println("Нет соединения с сервером. Попытка переподключения...");
        connectWithRetry();
        return connected;
    }

    private void connectWithRetry() {
        for (int attempt = 1; attempt <= MAX_RECONNECT_ATTEMPTS; attempt++) {
            System.out.print("Подключение к серверу " + host + ":" + port +
                    " (попытка " + attempt + "/" + MAX_RECONNECT_ATTEMPTS + ")...");
            if (connect()) {
                System.out.println(" Успешно!");
                return;
            }
            System.out.println(" Не удалось");

            if (attempt < MAX_RECONNECT_ATTEMPTS) {
                try {
                    Thread.sleep(RECONNECT_DELAY);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        System.err.println("Не удалось подключиться к серверу");
    }

    private boolean connect() {
        try {
            if (socket != null && !socket.isClosed()) disconnect();

            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), CONNECTION_TIMEOUT);
            socket.setSoTimeout(60000);
            socket.setTcpNoDelay(true);

            objectOutputStream = new ObjectOutputStream(socket.getOutputStream());
            objectOutputStream.flush();

            objectInputStream = new ObjectInputStream(socket.getInputStream());

            connected = true;
            return true;

        } catch (IOException e) {
            connected = false;
            return false;
        }
    }

    private void sendRequest(Request request) {
        if (!connected) {
            System.err.println("Нет соединения с сервером");
            return;
        }

        try {
            AuthenticatedRequest authRequest = new AuthenticatedRequest(request, currentUser, currentPassword);
            objectOutputStream.writeObject(authRequest);
            objectOutputStream.flush();
            objectOutputStream.reset();

            Response response = (Response) objectInputStream.readObject();
            handleResponse(response);

        } catch (IOException e) {
            System.err.println("Ошибка отправки: " + e.getMessage());
            connected = false;
        } catch (ClassNotFoundException e) {
            System.err.println("Ошибка получения ответа: " + e.getMessage());
        }
    }

    private void handleResponse(Response response) {
        if (response instanceof ShowResponse) {
            System.out.println(((ShowResponse) response).getMessage());
        } else if (response instanceof InfoResponse) {
            System.out.println(((InfoResponse) response).getMessage());
        } else {
            if (response.isSuccess()) {
                System.out.println(response.getMessage());
            } else {
                System.err.println("Ошибка: " + response.getMessage());
            }
        }
    }

    private Request parseCommand(String input) throws IOException {
        String[] parts = input.split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String argument = parts.length > 1 ? parts[1] : "";

        switch (command) {
            case "help":
                return new HelpRequest();
            case "info":
                return new InfoRequest();
            case "show":
                return new ShowRequest();
            case "clear":
                return new ClearRequest();
            case "shuffle":
                return new ShuffleRequest();

            case "remove_by_id":
                try {
                    return new RemoveByIdRequest(Long.parseLong(argument));
                } catch (NumberFormatException e) {
                    System.err.println("Неверный формат ID. Введите целое число.");
                    return null;
                }

            case "add":
                System.out.println("Введите данные для нового продукта:");
                Product product = readProduct();
                if (product == null) return null;
                return new AddRequest(product);

            case "update":
                try {
                    long id = Long.parseLong(argument);
                    System.out.println("Введите новые данные для продукта:");
                    Product updatedProduct = readProductForUpdate();
                    if (updatedProduct == null) return null;
                    return new UpdateRequest(id, updatedProduct);
                } catch (NumberFormatException e) {
                    System.err.println("Неверный формат ID. Введите целое число.");
                    return null;
                }

            case "add_if_max":
                System.out.println("Введите данные для нового продукта:");
                Product maxProduct = readProduct();
                if (maxProduct == null) return null;
                return new AddIfMaxRequest(maxProduct);

            case "remove_greater":
                System.out.println("Введите пороговый продукт:");
                Product thresholdProduct = readProduct();
                if (thresholdProduct == null) return null;
                return new RemoveGreaterRequest(thresholdProduct);

            case "filter_by_owner":
                System.out.print("Имя владельца: ");
                String ownerName = consoleReader.readLine();
                if (ownerName == null || ownerName.trim().isEmpty()) {
                    System.err.println("Имя владельца не может быть пустым");
                    return null;
                }
                Person owner = new Person();
                owner.setName(ownerName.trim());
                return new FilterByOwnerRequest(owner);

            case "filter_less_than_owner":
                System.out.print("Имя порогового владельца: ");
                String thresholdName = consoleReader.readLine();
                if (thresholdName == null || thresholdName.trim().isEmpty()) {
                    System.err.println("Имя владельца не может быть пустым");
                    return null;
                }
                Person threshold = new Person();
                threshold.setName(thresholdName.trim());
                return new FilterLessThanOwnerRequest(threshold);

            case "filter_greater_than_part_number":
                if (argument.isEmpty()) {
                    System.err.println("Не указан partNumber");
                    return null;
                }
                return new FilterGreaterThanPartNumberRequest(argument);

            case "execute_script":
                if (argument.isEmpty()) {
                    System.err.println("Не указано имя файла");
                    return null;
                }
                return parseExecuteScript(argument);

            default:
                System.err.println("Неизвестная команда: " + command);
                System.err.println("Введите 'help' для списка доступных команд");
                return null;
        }
    }

    // ======================== EXECUTE_SCRIPT ========================

    private Request parseExecuteScript(String fileName) throws IOException {
        File scriptFile = new File(fileName);

        if (!scriptFile.exists()) {
            System.err.println("Файл не найден: " + fileName);
            return null;
        }

        if (!scriptFile.canRead()) {
            System.err.println("Нет прав на чтение файла: " + fileName);
            return null;
        }

        List<String> commands = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(scriptFile))) {
            String line;
            StringBuilder currentCommand = new StringBuilder();
            boolean inMultiLineCommand = false;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("#")) continue;

                String[] lineParts = line.split("\\s+", 2);
                String commandName = lineParts[0].toLowerCase();

                boolean isMultiLine = commandName.equals("add") ||
                        commandName.equals("update") ||
                        commandName.equals("add_if_max") ||
                        commandName.equals("remove_greater");

                if (isMultiLine && !inMultiLineCommand) {
                    if (currentCommand.length() > 0) {
                        commands.add(currentCommand.toString());
                    }
                    currentCommand = new StringBuilder(line);
                    inMultiLineCommand = true;
                } else if (inMultiLineCommand) {
                    currentCommand.append("\n").append(line);
                    // Команда заканчивается после 12 строк
                    if (currentCommand.toString().split("\n").length >= 12) {
                        commands.add(currentCommand.toString());
                        currentCommand = new StringBuilder();
                        inMultiLineCommand = false;
                    }
                } else {
                    if (currentCommand.length() > 0) {
                        commands.add(currentCommand.toString());
                        currentCommand = new StringBuilder();
                    }
                    commands.add(line);
                }
            }

            if (currentCommand.length() > 0) {
                commands.add(currentCommand.toString());
            }
        }

        if (commands.isEmpty()) {
            System.err.println("Скрипт не содержит команд: " + fileName);
            return null;
        }

        System.out.println("Загружено " + commands.size() + " команд из файла: " + fileName);
        System.out.println("\n=== ВЫПОЛНЕНИЕ СКРИПТА: " + fileName + " ===\n");

        int successCount = 0;
        int errorCount = 0;

        for (int i = 0; i < commands.size(); i++) {
            String cmdLine = commands.get(i);
            String displayLine = cmdLine.replace("\n", " ");
            if (displayLine.length() > 80) {
                displayLine = displayLine.substring(0, 77) + "...";
            }
            System.out.println("[" + (i + 1) + "] " + displayLine);

            if (!ensureConnection()) {
                errorCount++;
                break;
            }

            Request request = parseCommandFromScript(cmdLine);
            if (request == null) {
                System.err.println("Ошибка парсинга команды " + (i + 1));
                errorCount++;
                break;
            }

            try {
                AuthenticatedRequest authRequest = new AuthenticatedRequest(request, currentUser, currentPassword);
                objectOutputStream.writeObject(authRequest);
                objectOutputStream.flush();
                objectOutputStream.reset();

                Response response = (Response) objectInputStream.readObject();

                if (response.isSuccess()) {
                    successCount++;
                    System.out.println("  ✓ " + response.getMessage());
                } else {
                    errorCount++;
                    System.err.println("  ✗ " + response.getMessage());
                    System.err.println("  ▶ Выполнение скрипта прервано на команде " + (i + 1));
                    break;
                }
            } catch (Exception e) {
                errorCount++;
                System.err.println("  ✗ Ошибка: " + e.getMessage());
                break;
            }
            System.out.println();
        }

        System.out.println("\n=== КОНЕЦ СКРИПТА ===");
        System.out.println("Выполнено успешно: " + successCount + ", ошибок: " + errorCount);

        return null;
    }

    private Request parseCommandFromScript(String commandLine) {
        String[] lines = commandLine.split("\n");
        String firstLine = lines[0];
        String[] parts = firstLine.split("\\s+", 2);
        String command = parts[0].toLowerCase();

        switch (command) {
            case "help": return new HelpRequest();
            case "info": return new InfoRequest();
            case "show": return new ShowRequest();
            case "clear": return new ClearRequest();
            case "shuffle": return new ShuffleRequest();

            case "remove_by_id":
                if (parts.length < 2) return null;
                try {
                    return new RemoveByIdRequest(Long.parseLong(parts[1]));
                } catch (NumberFormatException e) {
                    return null;
                }

            case "add":
                if (lines.length < 12) {
                    System.err.println("Недостаточно данных для add");
                    return null;
                }
                return new AddRequest(parseProductFromScript(lines));

            case "update":
                if (parts.length < 2) return null;
                if (lines.length < 2) return null;
                try {
                    long id = Long.parseLong(parts[1]);
                    Product product = parseProductFromScript(lines);
                    return product != null ? new UpdateRequest(id, product) : null;
                } catch (NumberFormatException e) {
                    return null;
                }

            case "add_if_max":
                if (lines.length < 12) return null;
                return new AddIfMaxRequest(parseProductFromScript(lines));

            case "remove_greater":
                if (lines.length < 12) return null;
                return new RemoveGreaterRequest(parseProductFromScript(lines));

            case "filter_by_owner":
                if (lines.length < 2) return null;
                Person owner = new Person();
                owner.setName(lines[1].trim());
                return new FilterByOwnerRequest(owner);

            case "filter_less_than_owner":
                if (lines.length < 2) return null;
                Person threshold = new Person();
                threshold.setName(lines[1].trim());
                return new FilterLessThanOwnerRequest(threshold);

            case "filter_greater_than_part_number":
                if (parts.length < 2) return null;
                return new FilterGreaterThanPartNumberRequest(parts[1]);

            default:
                System.err.println("Неизвестная команда в скрипте: " + command);
                return null;
        }
    }

    private Product parseProductFromScript(String[] lines) {
        try {
            Product product = new Product();
            product.setName(lines[1].trim());

            Coordinates coordinates = new Coordinates();
            coordinates.setX(Double.parseDouble(lines[2].trim()));
            coordinates.setY(Float.parseFloat(lines[3].trim()));
            product.setCoordinates(coordinates);

            product.setPrice(Long.parseLong(lines[4].trim()));

            if (lines.length > 5 && !lines[5].trim().isEmpty()) {
                product.setPartNumber(lines[5].trim());
            }
            if (lines.length > 6 && !lines[6].trim().isEmpty()) {
                product.setUnitOfMeasure(UnitOfMeasure.valueOf(lines[6].trim().toUpperCase()));
            }

            Person owner = new Person();
            owner.setName(lines[7].trim());
            owner.setBirthday(LocalDate.parse(lines[8].trim()));
            owner.setHeight(Long.parseLong(lines[9].trim()));

            if (lines.length > 10 && !lines[10].trim().isEmpty()) {
                owner.setWeight(Long.parseLong(lines[10].trim()));
            }
            if (lines.length > 11 && !lines[11].trim().isEmpty()) {
                owner.setNationality(Country.valueOf(lines[11].trim().toUpperCase()));
            }

            product.setOwner(owner);
            return product;

        } catch (Exception e) {
            System.err.println("Ошибка парсинга продукта: " + e.getMessage());
            return null;
        }
    }

    // ======================== МЕТОДЫ ВВОДА С ЗАЩИТОЙ ОТ ВЫЛЕТОВ ========================

    private Product readProduct() throws IOException {
        Product product = new Product();

        // Название
        while (true) {
            try {
                System.out.print("Название: ");
                String name = consoleReader.readLine();
                if (name == null || name.trim().isEmpty()) {
                    System.err.println("Ошибка: название не может быть пустым");
                    continue;
                }
                product.setName(name.trim());
                break;
            } catch (IllegalArgumentException e) {
                System.err.println("Ошибка: " + e.getMessage());
            }
        }

        // Координаты
        Coordinates coordinates = new Coordinates();

        while (true) {
            try {
                System.out.print("Координата X: ");
                String xStr = consoleReader.readLine();
                if (xStr == null || xStr.trim().isEmpty()) {
                    System.err.println("Ошибка: координата X не может быть пустой");
                    continue;
                }
                coordinates.setX(Double.parseDouble(xStr.trim()));
                break;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: введите число");
            }
        }

        while (true) {
            try {
                System.out.print("Координата Y: ");
                String yStr = consoleReader.readLine();
                if (yStr == null || yStr.trim().isEmpty()) {
                    System.err.println("Ошибка: координата Y не может быть пустой");
                    continue;
                }
                coordinates.setY(Float.parseFloat(yStr.trim()));
                break;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: введите число");
            }
        }
        product.setCoordinates(coordinates);

        // Цена
        while (true) {
            try {
                System.out.print("Цена (целое число > 0): ");
                String priceStr = consoleReader.readLine();
                if (priceStr == null || priceStr.trim().isEmpty()) {
                    System.err.println("Ошибка: цена не может быть пустой");
                    continue;
                }
                long price = Long.parseLong(priceStr.trim());
                if (price <= 0) {
                    System.err.println("Ошибка: цена должна быть больше 0");
                    continue;
                }
                product.setPrice(price);
                break;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: введите целое число");
            }
        }

        // Номер детали (опционально)
        System.out.print("Номер детали (пустая строка = null): ");
        String partNumber = consoleReader.readLine();
        if (partNumber != null && !partNumber.trim().isEmpty()) {
            product.setPartNumber(partNumber.trim());
        }

        // Единица измерения
        while (true) {
            System.out.print("Единица измерения (" + UnitOfMeasure.getAvailableValues() + ", пустая строка = null): ");
            String uomStr = consoleReader.readLine();
            if (uomStr == null || uomStr.trim().isEmpty()) {
                product.setUnitOfMeasure(null);
                break;
            }
            try {
                product.setUnitOfMeasure(UnitOfMeasure.valueOf(uomStr.trim().toUpperCase()));
                break;
            } catch (IllegalArgumentException e) {
                System.err.println("Ошибка: доступны: " + UnitOfMeasure.getAvailableValues());
            }
        }

        product.setOwner(readPerson());

        return product;
    }

    private Person readPerson() throws IOException {
        Person person = new Person();

        // Имя владельца
        while (true) {
            try {
                System.out.print("Имя владельца: ");
                String name = consoleReader.readLine();
                if (name == null || name.trim().isEmpty()) {
                    System.err.println("Ошибка: имя владельца не может быть пустым");
                    continue;
                }
                person.setName(name.trim());
                break;
            } catch (IllegalArgumentException e) {
                System.err.println("Ошибка: " + e.getMessage());
            }
        }

        // Дата рождения
        while (true) {
            try {
                System.out.print("Дата рождения (yyyy-MM-dd): ");
                String birthdayStr = consoleReader.readLine();
                if (birthdayStr == null || birthdayStr.trim().isEmpty()) {
                    System.err.println("Ошибка: дата рождения не может быть пустой");
                    continue;
                }
                LocalDate birthday = LocalDate.parse(birthdayStr.trim());
                if (birthday.isAfter(LocalDate.now())) {
                    System.err.println("Ошибка: дата не может быть в будущем");
                    continue;
                }
                person.setBirthday(birthday);
                break;
            } catch (DateTimeParseException e) {
                System.err.println("Ошибка: формат yyyy-MM-dd");
            }
        }

        // Рост
        while (true) {
            try {
                System.out.print("Рост (целое число > 0): ");
                String heightStr = consoleReader.readLine();
                if (heightStr == null || heightStr.trim().isEmpty()) {
                    System.err.println("Ошибка: рост не может быть пустым");
                    continue;
                }
                long height = Long.parseLong(heightStr.trim());
                if (height <= 0) {
                    System.err.println("Ошибка: рост должен быть больше 0");
                    continue;
                }
                person.setHeight(height);
                break;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: введите целое число");
            }
        }

        // Вес (опционально)
        System.out.print("Вес (целое число > 0, пустая строка = null): ");
        String weightStr = consoleReader.readLine();
        if (weightStr != null && !weightStr.trim().isEmpty()) {
            try {
                long weight = Long.parseLong(weightStr.trim());
                if (weight > 0) {
                    person.setWeight(weight);
                }
            } catch (NumberFormatException e) {
                System.err.println("Неверный формат веса, поле будет пропущено");
            }
        }

        // Национальность
        while (true) {
            System.out.print("Национальность (" + Country.getAvailableValues() + ", пустая строка = null): ");
            String nationalityStr = consoleReader.readLine();
            if (nationalityStr == null || nationalityStr.trim().isEmpty()) {
                person.setNationality(null);
                break;
            }
            try {
                person.setNationality(Country.valueOf(nationalityStr.trim().toUpperCase()));
                break;
            } catch (IllegalArgumentException e) {
                System.err.println("Ошибка: доступны: " + Country.getAvailableValues());
            }
        }

        return person;
    }

    private Product readProductForUpdate() throws IOException {
        Product product = new Product();

        System.out.print("Название (пустая строка = оставить): ");
        String name = consoleReader.readLine();
        if (name != null && !name.trim().isEmpty()) {
            product.setName(name.trim());
        }

        System.out.print("Координата X (пустая строка = оставить): ");
        String xStr = consoleReader.readLine();
        if (xStr != null && !xStr.trim().isEmpty()) {
            try {
                Coordinates coords = new Coordinates();
                coords.setX(Double.parseDouble(xStr.trim()));
                System.out.print("Координата Y: ");
                String yStr = consoleReader.readLine();
                coords.setY(Float.parseFloat(yStr.trim()));
                product.setCoordinates(coords);
            } catch (NumberFormatException e) {
                System.err.println("Неверный формат координат, поле не будет обновлено");
            }
        }

        System.out.print("Цена (пустая строка = оставить): ");
        String priceStr = consoleReader.readLine();
        if (priceStr != null && !priceStr.trim().isEmpty()) {
            try {
                long price = Long.parseLong(priceStr.trim());
                if (price > 0) {
                    product.setPrice(price);
                }
            } catch (NumberFormatException e) {
                System.err.println("Неверный формат цены, поле не будет обновлено");
            }
        }

        System.out.print("Номер детали (пустая строка = оставить): ");
        String partNumber = consoleReader.readLine();
        if (partNumber != null && !partNumber.trim().isEmpty()) {
            product.setPartNumber(partNumber.trim());
        }

        System.out.print("Единица измерения (пустая строка = оставить): ");
        String uomStr = consoleReader.readLine();
        if (uomStr != null && !uomStr.trim().isEmpty()) {
            try {
                product.setUnitOfMeasure(UnitOfMeasure.valueOf(uomStr.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.err.println("Некорректная единица измерения, поле не будет обновлено");
            }
        }

        System.out.println("Введите данные владельца (пустая строка = оставить):");
        Person owner = readPersonForUpdate();
        if (owner.getName() != null) {
            product.setOwner(owner);
        }

        return product;
    }

    private Person readPersonForUpdate() throws IOException {
        Person person = new Person();

        System.out.print("Имя владельца (пустая строка = оставить): ");
        String name = consoleReader.readLine();
        if (name == null || name.trim().isEmpty()) return person;
        person.setName(name.trim());

        System.out.print("Дата рождения (yyyy-MM-dd, пустая строка = оставить): ");
        String birthdayStr = consoleReader.readLine();
        if (birthdayStr != null && !birthdayStr.trim().isEmpty()) {
            try {
                person.setBirthday(LocalDate.parse(birthdayStr.trim()));
            } catch (DateTimeParseException e) {
                System.err.println("Неверный формат даты, поле не будет обновлено");
            }
        }

        System.out.print("Рост (пустая строка = оставить): ");
        String heightStr = consoleReader.readLine();
        if (heightStr != null && !heightStr.trim().isEmpty()) {
            try {
                long height = Long.parseLong(heightStr.trim());
                if (height > 0) {
                    person.setHeight(height);
                }
            } catch (NumberFormatException e) {
                System.err.println("Неверный формат роста, поле не будет обновлено");
            }
        }

        System.out.print("Вес (пустая строка = оставить): ");
        String weightStr = consoleReader.readLine();
        if (weightStr != null && !weightStr.trim().isEmpty()) {
            try {
                long weight = Long.parseLong(weightStr.trim());
                if (weight > 0) {
                    person.setWeight(weight);
                }
            } catch (NumberFormatException e) {
                System.err.println("Неверный формат веса, поле не будет обновлено");
            }
        }

        System.out.print("Национальность (пустая строка = оставить): ");
        String nationalityStr = consoleReader.readLine();
        if (nationalityStr != null && !nationalityStr.trim().isEmpty()) {
            try {
                person.setNationality(Country.valueOf(nationalityStr.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.err.println("Неверная национальность, поле не будет обновлено");
            }
        }

        return person;
    }

    private void disconnect() {
        try {
            if (objectOutputStream != null) objectOutputStream.close();
        } catch (IOException e) {}
        try {
            if (objectInputStream != null) objectInputStream.close();
        } catch (IOException e) {}
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {}
        connected = false;
    }
}