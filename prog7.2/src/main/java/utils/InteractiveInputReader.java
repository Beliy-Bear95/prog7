package utils;

import common.models.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.logging.Logger;

/**
 * Класс для интерактивного ввода данных.
 * Поддерживает как консольный ввод, так и чтение из скриптов.
 *
 * @author Ёшин Игорь Львович
 * @version 4.0 (без IdGenerator)
 */
public class InteractiveInputReader {

    private static final Logger LOGGER = Logger.getLogger(InteractiveInputReader.class.getName());

    private BufferedReader reader;
    private boolean interactive;

    /**
     * Конструктор для интерактивного ввода из консоли.
     *
     * @param reader BufferedReader для чтения
     */
    public InteractiveInputReader(BufferedReader reader) {
        this.reader = reader;
        this.interactive = true;
    }

    /**
     * Конструктор для неинтерактивного ввода (из скрипта).
     *
     * @param reader BufferedReader для чтения
     * @param interactive флаг интерактивности
     */
    public InteractiveInputReader(BufferedReader reader, boolean interactive) {
        this.reader = reader;
        this.interactive = interactive;
    }

    /**
     * Читает строку с выводом приглашения (если интерактивный режим).
     *
     * @param prompt приглашение для ввода
     * @return введенная строка
     * @throws IOException при ошибке чтения
     */
    public String readLine(String prompt) throws IOException {
        if (interactive && prompt != null) {
            System.out.print(prompt);
        }
        String line = reader.readLine();
        if (line != null) {
            line = line.trim();
        }
        return line;
    }

    /**
     * Создает объект Product из ввода (без генерации ID).
     * ID будет сгенерирован БД при вставке.
     *
     * @return созданный продукт
     * @throws IOException при ошибке чтения
     */
    public Product readProduct() throws IOException {
        Product product = new Product();

        // name (не может быть null)
        String name = readLine(interactive ? "Введите название продукта: " : null);
        if (name == null || name.trim().isEmpty()) {
            throw new IOException("Название продукта не может быть пустым");
        }
        product.setName(name.trim());

        // coordinates
        product.setCoordinates(readCoordinates());

        // price (не может быть null, > 0)
        String priceStr = readLine(interactive ? "Введите цену (целое число > 0): " : null);
        if (priceStr == null || priceStr.trim().isEmpty()) {
            throw new IOException("Цена не может быть пустой");
        }
        try {
            long price = Long.parseLong(priceStr.trim());
            if (price <= 0) {
                throw new IOException("Цена должна быть больше 0");
            }
            if (price > 1_000_000_000) {
                throw new IOException("Цена не может превышать 1 000 000 000");
            }
            product.setPrice(price);
        } catch (NumberFormatException e) {
            throw new IOException("Цена должна быть целым числом");
        }

        // partNumber (может быть null, но не пустой)
        String partNumber = readLine(interactive ? "Введите номер детали (пустая строка = null): " : null);
        if (partNumber != null && !partNumber.trim().isEmpty()) {
            product.setPartNumber(partNumber.trim());
        }

        // unitOfMeasure (может быть null)
        String uomStr = readLine(interactive ?
                "Введите единицу измерения (" + UnitOfMeasure.getAvailableValues() + ", пустая строка = null): " :
                null);
        if (uomStr != null && !uomStr.trim().isEmpty()) {
            try {
                product.setUnitOfMeasure(UnitOfMeasure.valueOf(uomStr.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                LOGGER.warning("Некорректная единица измерения: " + uomStr);
            }
        }

        // owner (не может быть null)
        product.setOwner(readPerson());

        return product;
    }

    /**
     * Создает объект Product из ввода для обновления (без ID и даты).
     *
     * @return созданный продукт
     * @throws IOException при ошибке чтения
     */
    public Product readProductForUpdate() throws IOException {
        Product product = new Product();

        // name (может быть null - значит не менять)
        String name = readLine(interactive ? "Введите название (пустая строка = оставить): " : null);
        if (name != null && !name.trim().isEmpty()) {
            product.setName(name.trim());
        }

        // coordinates (может быть null - значит не менять)
        String xStr = readLine(interactive ? "Введите координату X (пустая строка = оставить): " : null);
        if (xStr != null && !xStr.trim().isEmpty()) {
            try {
                Coordinates coords = new Coordinates();
                coords.setX(Double.parseDouble(xStr.trim()));
                String yStr = readLine(interactive ? "Введите координату Y: " : null);
                if (yStr != null && !yStr.trim().isEmpty()) {
                    coords.setY(Float.parseFloat(yStr.trim()));
                }
                product.setCoordinates(coords);
            } catch (NumberFormatException e) {
                LOGGER.warning("Неверный формат координат: " + e.getMessage());
            }
        }

        // price (может быть null - значит не менять)
        String priceStr = readLine(interactive ? "Введите цену (пустая строка = оставить): " : null);
        if (priceStr != null && !priceStr.trim().isEmpty()) {
            try {
                long price = Long.parseLong(priceStr.trim());
                if (price > 0 && price <= 1_000_000_000) {
                    product.setPrice(price);
                } else {
                    LOGGER.warning("Цена должна быть больше 0 и не превышать 1 000 000 000");
                }
            } catch (NumberFormatException e) {
                LOGGER.warning("Неверный формат цены: " + e.getMessage());
            }
        }

        // partNumber (может быть null - значит не менять)
        String partNumber = readLine(interactive ? "Введите номер детали (пустая строка = оставить): " : null);
        if (partNumber != null && !partNumber.trim().isEmpty()) {
            product.setPartNumber(partNumber.trim());
        } else if (partNumber != null && partNumber.trim().isEmpty()) {
            product.setPartNumber(null);
        }

        // unitOfMeasure (может быть null - значит не менять)
        String uomStr = readLine(interactive ? "Введите единицу измерения (пустая строка = оставить): " : null);
        if (uomStr != null && !uomStr.trim().isEmpty()) {
            try {
                product.setUnitOfMeasure(UnitOfMeasure.valueOf(uomStr.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                LOGGER.warning("Некорректная единица измерения: " + uomStr);
            }
        } else if (uomStr != null && uomStr.trim().isEmpty()) {
            product.setUnitOfMeasure(null);
        }

        // owner (может быть null - значит не менять)
        Person owner = readPersonForUpdate();
        if (owner.getName() != null) {
            product.setOwner(owner);
        }

        return product;
    }

    /**
     * Создает объект Coordinates из ввода.
     *
     * @return созданные координаты
     * @throws IOException при ошибке чтения
     */
    public Coordinates readCoordinates() throws IOException {
        Coordinates coordinates = new Coordinates();

        String xStr = readLine(interactive ? "Введите координату X (double): " : null);
        if (xStr == null || xStr.trim().isEmpty()) {
            throw new IOException("Координата X не может быть пустой");
        }
        try {
            coordinates.setX(Double.parseDouble(xStr.trim()));
        } catch (NumberFormatException e) {
            throw new IOException("Координата X должна быть числом");
        }

        String yStr = readLine(interactive ? "Введите координату Y (float): " : null);
        if (yStr == null || yStr.trim().isEmpty()) {
            throw new IOException("Координата Y не может быть пустой");
        }
        try {
            coordinates.setY(Float.parseFloat(yStr.trim()));
        } catch (NumberFormatException e) {
            throw new IOException("Координата Y должна быть числом");
        }

        return coordinates;
    }

    /**
     * Создает объект Person из ввода.
     *
     * @return созданного владельца
     * @throws IOException при ошибке чтения
     */
    public Person readPerson() throws IOException {
        Person person = new Person();

        // name (не может быть null)
        String name = readLine(interactive ? "Введите имя владельца: " : null);
        if (name == null || name.trim().isEmpty()) {
            throw new IOException("Имя владельца не может быть пустым");
        }
        person.setName(name.trim());

        // birthday (не может быть null)
        String birthdayStr = readLine(interactive ? "Введите дату рождения (yyyy-MM-dd): " : null);
        if (birthdayStr == null || birthdayStr.trim().isEmpty()) {
            throw new IOException("Дата рождения не может быть пустой");
        }
        try {
            LocalDate birthday = LocalDate.parse(birthdayStr.trim());
            if (birthday.isAfter(LocalDate.now())) {
                throw new IOException("Дата рождения не может быть в будущем");
            }
            if (birthday.isBefore(LocalDate.now().minusYears(150))) {
                throw new IOException("Слишком большой возраст (более 150 лет)");
            }
            person.setBirthday(birthday);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IOException("Дата должна быть в формате yyyy-MM-dd");
        }

        // height (> 0)
        String heightStr = readLine(interactive ? "Введите рост (целое число > 0): " : null);
        if (heightStr == null || heightStr.trim().isEmpty()) {
            throw new IOException("Рост не может быть пустым");
        }
        try {
            long height = Long.parseLong(heightStr.trim());
            if (height <= 0) {
                throw new IOException("Рост должен быть больше 0");
            }
            if (height > 300) {
                throw new IOException("Рост не может быть больше 300 см");
            }
            person.setHeight(height);
        } catch (NumberFormatException e) {
            throw new IOException("Рост должен быть целым числом");
        }

        // weight (может быть null, > 0)
        String weightStr = readLine(interactive ? "Введите вес (целое число > 0, пустая строка = null): " : null);
        if (weightStr != null && !weightStr.trim().isEmpty()) {
            try {
                long weight = Long.parseLong(weightStr.trim());
                if (weight <= 0) {
                    LOGGER.warning("Вес должен быть больше 0, поле будет установлено в null");
                } else if (weight > 500) {
                    LOGGER.warning("Вес не может быть больше 500 кг, поле будет установлено в null");
                } else {
                    person.setWeight(weight);
                }
            } catch (NumberFormatException e) {
                LOGGER.warning("Неверный формат веса, поле будет установлено в null");
            }
        }

        // nationality (может быть null)
        String nationalityStr = readLine(interactive ?
                "Введите национальность (" + Country.getAvailableValues() + ", пустая строка = null): " :
                null);
        if (nationalityStr != null && !nationalityStr.trim().isEmpty()) {
            try {
                person.setNationality(Country.valueOf(nationalityStr.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                LOGGER.warning("Некорректная национальность: " + nationalityStr);
            }
        }

        return person;
    }

    /**
     * Создает объект Person из ввода для обновления.
     *
     * @return созданного владельца (только с изменёнными полями)
     * @throws IOException при ошибке чтения
     */
    public Person readPersonForUpdate() throws IOException {
        Person person = new Person();

        // name (может быть null - значит не менять)
        String name = readLine(interactive ? "Введите имя владельца (пустая строка = оставить): " : null);
        if (name != null && !name.trim().isEmpty()) {
            person.setName(name.trim());
        } else {
            return person;
        }

        // birthday (может быть null - значит не менять)
        String birthdayStr = readLine(interactive ? "Введите дату рождения (пустая строка = оставить): " : null);
        if (birthdayStr != null && !birthdayStr.trim().isEmpty()) {
            try {
                LocalDate birthday = LocalDate.parse(birthdayStr.trim());
                if (!birthday.isAfter(LocalDate.now()) &&
                        !birthday.isBefore(LocalDate.now().minusYears(150))) {
                    person.setBirthday(birthday);
                } else {
                    LOGGER.warning("Некорректная дата рождения, поле не будет обновлено");
                }
            } catch (java.time.format.DateTimeParseException e) {
                LOGGER.warning("Неверный формат даты, поле не будет обновлено");
            }
        }

        // height (может быть null - значит не менять)
        String heightStr = readLine(interactive ? "Введите рост (пустая строка = оставить): " : null);
        if (heightStr != null && !heightStr.trim().isEmpty()) {
            try {
                long height = Long.parseLong(heightStr.trim());
                if (height > 0 && height <= 300) {
                    person.setHeight(height);
                } else {
                    LOGGER.warning("Рост должен быть больше 0 и не больше 300, поле не будет обновлено");
                }
            } catch (NumberFormatException e) {
                LOGGER.warning("Неверный формат роста, поле не будет обновлено");
            }
        }

        // weight (может быть null - значит не менять)
        String weightStr = readLine(interactive ? "Введите вес (пустая строка = оставить): " : null);
        if (weightStr != null && !weightStr.trim().isEmpty()) {
            try {
                long weight = Long.parseLong(weightStr.trim());
                if (weight > 0 && weight <= 500) {
                    person.setWeight(weight);
                } else {
                    LOGGER.warning("Вес должен быть больше 0 и не больше 500, поле не будет обновлено");
                }
            } catch (NumberFormatException e) {
                LOGGER.warning("Неверный формат веса, поле не будет обновлено");
            }
        }

        // nationality (может быть null - значит не менять)
        String nationalityStr = readLine(interactive ? "Введите национальность (пустая строка = оставить): " : null);
        if (nationalityStr != null && !nationalityStr.trim().isEmpty()) {
            try {
                person.setNationality(Country.valueOf(nationalityStr.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                LOGGER.warning("Некорректная национальность, поле не будет обновлено");
            }
        }

        return person;
    }

    /**
     * Создает объект Person из ввода для фильтрации (только имя).
     *
     * @return созданного владельца (только с именем)
     * @throws IOException при ошибке чтения
     */
    public Person readPersonForFilter() throws IOException {
        Person person = new Person();
        String name = readLine(interactive ? "Введите имя владельца: " : null);
        if (name == null || name.trim().isEmpty()) {
            throw new IOException("Имя владельца не может быть пустым");
        }
        person.setName(name.trim());
        return person;
    }
}