package server;

import common.requests.*;
import common.responses.*;
import common.models.*;
import java.sql.SQLException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.logging.Logger;

/**
 * Обработчик запросов с поддержкой авторизации и БД.
 *
 * @author Ёшин Игорь Львович
 * @version 2.0
 */
public class RequestProcessor {

    private static final Logger LOGGER = Logger.getLogger(RequestProcessor.class.getName());

    private final ProductCollection collection;
    private final DatabaseService dbService;
    private final AuthService authService;

    public RequestProcessor() {
        this.collection = new ProductCollection();
        this.dbService = DatabaseService.getInstance();
        this.authService = new AuthService(dbService);
        loadCollectionFromDB();
    }

    private void loadCollectionFromDB() {
        try {
            List<Product> products = dbService.loadAllProducts();
            for (Product p : products) {
                collection.add(p, p.getCreatedBy());
            }
            LOGGER.info("Коллекция загружена из БД. Элементов: " + products.size());
        } catch (SQLException e) {
            LOGGER.severe("Ошибка загрузки коллекции: " + e.getMessage());
        }
    }

    public Response processRegister(RegisterRequest request) {
        String login = request.getLogin();
        String password = request.getPassword();

        if (!AuthService.isValidLogin(login)) {
            return new ErrorResponse("Неверный логин. Логин должен содержать 3-50 символов (буквы, цифры, _)");
        }
        if (!AuthService.isValidPassword(password)) {
            return new ErrorResponse("Неверный пароль. Пароль должен содержать 4-100 символов");
        }

        if (authService.register(login, password)) {
            return new SuccessResponse("Регистрация успешна! Теперь вы можете войти.");
        } else {
            return new ErrorResponse("Ошибка регистрации. Возможно, логин уже занят.");
        }
    }

    public Response processLogin(LoginRequest request) {
        String login = request.getLogin();
        String password = request.getPassword();

        if (authService.authenticate(login, password)) {
            return new SuccessResponse("Вход выполнен успешно!");
        } else {
            return new ErrorResponse("Неверный логин или пароль");
        }
    }

    public Response processRequest(Request request, String login, String password) {
        if (!authService.authenticate(login, password)) {
            return new ErrorResponse("Ошибка авторизации. Неверный логин или пароль.");
        }

        LOGGER.info("Обработка запроса: " + request.getCommandName() + " от: " + login);

        if (request instanceof AddRequest) {
            return handleAdd((AddRequest) request, login);
        } else if (request instanceof UpdateRequest) {
            return handleUpdate((UpdateRequest) request, login);
        } else if (request instanceof RemoveByIdRequest) {
            return handleRemoveById((RemoveByIdRequest) request, login);
        } else if (request instanceof ClearRequest) {
            return handleClear(login);
        } else if (request instanceof ShowRequest) {
            return handleShow();
        } else if (request instanceof InfoRequest) {
            return handleInfo();
        } else if (request instanceof HelpRequest) {
            return handleHelp();
        } else if (request instanceof AddIfMaxRequest) {
            return handleAddIfMax((AddIfMaxRequest) request, login);
        } else if (request instanceof ShuffleRequest) {
            return handleShuffle();
        } else if (request instanceof RemoveGreaterRequest) {
            return handleRemoveGreater((RemoveGreaterRequest) request, login);
        } else if (request instanceof FilterByOwnerRequest) {
            return handleFilterByOwner((FilterByOwnerRequest) request);
        } else if (request instanceof FilterLessThanOwnerRequest) {
            return handleFilterLessThanOwner((FilterLessThanOwnerRequest) request);
        } else if (request instanceof FilterGreaterThanPartNumberRequest) {
            return handleFilterGreaterThanPartNumber((FilterGreaterThanPartNumberRequest) request);
        }

        return new ErrorResponse("Неизвестная команда");
    }

    private Response handleAdd(AddRequest request, String login) {
        try {
            Product product = request.getProduct();

            if (product.getName() == null || product.getName().trim().isEmpty()) {
                return new ErrorResponse("Название не может быть пустым");
            }
            if (product.getCoordinates() == null) {
                return new ErrorResponse("Координаты не могут быть null");
            }
            if (product.getPrice() == null || product.getPrice() <= 0) {
                return new ErrorResponse("Цена должна быть больше 0");
            }
            if (product.getOwner() == null) {
                return new ErrorResponse("Владелец не может быть null");
            }

            long newId = dbService.insertProduct(product, login);
            product.setId(newId);
            product.setCreationDate(ZonedDateTime.now());

            synchronized (collection) {
                collection.add(product, login);
            }

            return new SuccessResponse("Продукт успешно добавлен. ID: " + newId);

        } catch (SQLException e) {
            return new ErrorResponse("Ошибка БД: " + e.getMessage());
        }
    }

    private Response handleUpdate(UpdateRequest request, String login) {
        long id = request.getId();
        Product newProduct = request.getProduct();

        synchronized (collection) {
            Product existing = collection.findById(id);
            if (existing == null) {
                return new ErrorResponse("Продукт с ID " + id + " не найден");
            }

            if (!collection.isOwner(id, login)) {
                return new ErrorResponse("У вас нет прав на изменение этого объекта");
            }

            try {
                newProduct.setId(id);
                if (!dbService.updateProduct(newProduct)) {
                    return new ErrorResponse("Ошибка обновления в БД");
                }

                collection.updateById(id, newProduct);
                return new SuccessResponse("Продукт с ID " + id + " успешно обновлён");

            } catch (SQLException e) {
                return new ErrorResponse("Ошибка БД: " + e.getMessage());
            }
        }
    }

    private Response handleRemoveById(RemoveByIdRequest request, String login) {
        long id = request.getId();

        synchronized (collection) {
            Product existing = collection.findById(id);
            if (existing == null) {
                return new ErrorResponse("Продукт с ID " + id + " не найден");
            }

            if (!collection.isOwner(id, login)) {
                return new ErrorResponse("У вас нет прав на удаление этого объекта");
            }

            try {
                dbService.deleteProduct(id);
                collection.removeById(id);
                return new SuccessResponse("Продукт с ID " + id + " успешно удалён");

            } catch (SQLException e) {
                return new ErrorResponse("Ошибка БД: " + e.getMessage());
            }
        }
    }

    private Response handleClear(String login) {
        synchronized (collection) {
            List<Product> allProducts = collection.getAll();
            List<Long> toDelete = allProducts.stream()
                    .filter(p -> collection.isOwner(p.getId(), login))
                    .map(Product::getId)
                    .collect(Collectors.toList());

            int deletedCount = 0;
            for (Long id : toDelete) {
                try {
                    dbService.deleteProduct(id);
                    collection.removeById(id);
                    deletedCount++;
                } catch (SQLException e) {
                    LOGGER.warning("Не удалось удалить продукт " + id);
                }
            }

            return new SuccessResponse("Удалено ваших объектов: " + deletedCount);
        }
    }

    private Response handleShow() {
        List<Product> products;
        synchronized (collection) {
            products = collection.getAll();
        }
        products.sort(Product::compareTo);
        return new ShowResponse(products, products.size());
    }

    private Response handleInfo() {
        int size;
        synchronized (collection) {
            size = collection.size();
        }

        String info = """
            === Информация о коллекции ===
            Тип коллекции: Stack
            Дата инициализации: """ + collection.getInitializationDate() + """
            Количество элементов: """ + size;

        return new SuccessResponse(info);
    }

    private Response handleHelp() {
        String help = """
            ╔══════════════════════════════════════════════════════════════╗
            ║                    ДОСТУПНЫЕ КОМАНДЫ                          ║
            ╠══════════════════════════════════════════════════════════════╣
            ║ register login password       - регистрация                  ║
            ║ login login password          - вход в систему               ║
            ║ help                          - справка                      ║
            ║ info                          - информация                   ║
            ║ show                          - показать все                 ║
            ║ add                           - добавить элемент             ║
            ║ update id                     - обновить элемент             ║
            ║ remove_by_id id               - удалить по ID                ║
            ║ clear                         - очистить свои объекты        ║
            ║ exit                          - завершить клиент             ║
            ║ add_if_max                    - добавить если макс           ║
            ║ shuffle                       - перемешать                   ║
            ║ remove_greater                - удалить большие              ║
            ║ filter_by_owner               - фильтр по владельцу          ║
            ║ filter_less_than_owner        - фильтр (владелец <)          ║
            ║ filter_greater_than_part_number - фильтр (partNumber >)      ║
            ╚══════════════════════════════════════════════════════════════╝
            """;
        return new SuccessResponse(help);
    }

    private Response handleAddIfMax(AddIfMaxRequest request, String login) {
        Product product = request.getProduct();

        synchronized (collection) {
            Product max = collection.getMax();

            if (max == null || product.isGreaterThan(max)) {
                try {
                    long newId = dbService.insertProduct(product, login);
                    product.setId(newId);
                    product.setCreationDate(ZonedDateTime.now());
                    collection.add(product, login);
                    return new SuccessResponse("Элемент добавлен. ID: " + newId);
                } catch (SQLException e) {
                    return new ErrorResponse("Ошибка БД: " + e.getMessage());
                }
            } else {
                return new ErrorResponse("Элемент не добавлен: не превышает максимальный");
            }
        }
    }

    private Response handleShuffle() {
        synchronized (collection) {
            if (collection.isEmpty()) {
                return new ErrorResponse("Коллекция пуста");
            }
            collection.shuffle();
            return new SuccessResponse("Элементы перемешаны");
        }
    }

    private Response handleRemoveGreater(RemoveGreaterRequest request, String login) {
        Product threshold = request.getThreshold();

        synchronized (collection) {
            List<Product> allProducts = collection.getAll();
            List<Long> toDelete = allProducts.stream()
                    .filter(p -> p.compareTo(threshold) > 0 && collection.isOwner(p.getId(), login))
                    .map(Product::getId)
                    .collect(Collectors.toList());

            int deletedCount = 0;
            for (Long id : toDelete) {
                try {
                    dbService.deleteProduct(id);
                    collection.removeById(id);
                    deletedCount++;
                } catch (SQLException e) {
                    LOGGER.warning("Не удалось удалить продукт " + id);
                }
            }

            return new SuccessResponse("Удалено ваших элементов: " + deletedCount);
        }
    }

    private Response handleFilterByOwner(FilterByOwnerRequest request) {
        Person owner = request.getOwner();
        List<Product> filtered;
        synchronized (collection) {
            filtered = collection.filterByOwner(owner);
        }
        return new ShowResponse(filtered, filtered.size());
    }

    private Response handleFilterLessThanOwner(FilterLessThanOwnerRequest request) {
        Person threshold = request.getOwner();
        List<Product> filtered;
        synchronized (collection) {
            filtered = collection.filterLessThanOwner(threshold);
        }
        return new ShowResponse(filtered, filtered.size());
    }

    private Response handleFilterGreaterThanPartNumber(FilterGreaterThanPartNumberRequest request) {
        String partNumber = request.getPartNumber();
        List<Product> filtered;
        synchronized (collection) {
            filtered = collection.filterGreaterThanPartNumber(partNumber);
        }
        return new ShowResponse(filtered, filtered.size());
    }

    public void saveCollection() {
        LOGGER.info("Коллекция уже сохранена в БД");
    }
}