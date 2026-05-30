package client;

import common.models.*;
import server.*;
import utils.InputValidator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.logging.Logger;

/**
 * Класс для чтения команд из консоли с валидацией.
 * При неверном вводе не вылетает, а запрашивает повторный ввод.
 *
 * @author Ёшин Игорь Львович
 * @version 1.0
 */
public class ConsoleReader {

    private static final Logger LOGGER = Logger.getLogger(ConsoleReader.class.getName());
    private final BufferedReader reader;

    public ConsoleReader() {
        this.reader = new BufferedReader(new InputStreamReader(System.in));
    }

    public String readLine() throws IOException {
        return reader.readLine();
    }

    // ======================== ОСНОВНЫЕ МЕТОДЫ ВВОДА ========================

    public String readValidatedString(String prompt, String fieldName, int maxLength) throws IOException {
        while (true) {
            System.out.print(prompt);
            String value = reader.readLine();
            if (value == null) {
                System.err.println("Ошибка: ввод не может быть пустым");
                continue;
            }
            value = value.trim();
            if (value.isEmpty()) {
                System.err.println("Ошибка: поле '" + fieldName + "' не может быть пустым");
                continue;
            }
            if (value.length() > maxLength) {
                System.err.printf("Ошибка: %s не может быть длиннее %d символов%n", fieldName, maxLength);
                continue;
            }
            return value;
        }
    }

    public String readOptionalString(String prompt, int maxLength) throws IOException {
        System.out.print(prompt);
        String value = reader.readLine();
        if (value == null || value.trim().isEmpty()) return "";
        String trimmed = value.trim();
        if (maxLength > 0 && trimmed.length() > maxLength) {
            System.err.println("Предупреждение: Строка обрезана до " + maxLength + " символов");
            return trimmed.substring(0, maxLength);
        }
        return trimmed;
    }

    public double readValidatedDouble(String prompt, String fieldName, double min, double max) throws IOException {
        while (true) {
            System.out.print(prompt);
            String value = reader.readLine();
            if (value == null) continue;
            if (value.trim().isEmpty()) {
                System.err.println("Ошибка: поле '" + fieldName + "' не может быть пустым");
                continue;
            }
            try {
                double result = Double.parseDouble(value.trim());
                if (result < min || result > max) {
                    System.err.printf("Ошибка: %s должна быть в диапазоне [%.0f, %.0f]%n", fieldName, min, max);
                    continue;
                }
                return result;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: '" + value + "' не является числом");
            }
        }
    }

    public float readValidatedFloat(String prompt, String fieldName, float min, float max) throws IOException {
        while (true) {
            System.out.print(prompt);
            String value = reader.readLine();
            if (value == null) continue;
            if (value.trim().isEmpty()) {
                System.err.println("Ошибка: поле '" + fieldName + "' не может быть пустым");
                continue;
            }
            try {
                float result = Float.parseFloat(value.trim());
                if (result < min || result > max) {
                    System.err.printf("Ошибка: %s должна быть в диапазоне [%.0f, %.0f]%n", fieldName, min, max);
                    continue;
                }
                return result;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: '" + value + "' не является числом");
            }
        }
    }

    public long readValidatedLong(String prompt, String fieldName, long min, long max) throws IOException {
        while (true) {
            System.out.print(prompt);
            String value = reader.readLine();
            if (value == null) continue;
            if (value.trim().isEmpty()) {
                System.err.println("Ошибка: поле '" + fieldName + "' не может быть пустым");
                continue;
            }
            try {
                long result = Long.parseLong(value.trim());
                if (result < min || result > max) {
                    System.err.printf("Ошибка: %s должна быть в диапазоне [%d, %d]%n", fieldName, min, max);
                    continue;
                }
                if (result <= 0) {
                    System.err.printf("Ошибка: %s должна быть больше 0%n", fieldName);
                    continue;
                }
                return result;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: '" + value + "' не является целым числом");
            }
        }
    }

    public Long readValidatedPrice() throws IOException {
        while (true) {
            System.out.print("Цена (целое число > 0): ");
            String value = reader.readLine();
            if (value == null) continue;
            if (value.trim().isEmpty()) {
                System.err.println("Ошибка: цена не может быть пустой");
                continue;
            }
            try {
                long price = Long.parseLong(value.trim());
                if (price <= 0) {
                    System.err.println("Ошибка: цена должна быть больше 0");
                    continue;
                }
                if (price > 1_000_000_000) {
                    System.err.println("Ошибка: цена не может превышать 1 000 000 000");
                    continue;
                }
                return price;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: '" + value + "' не является целым числом");
            }
        }
    }

    public LocalDate readValidatedDate() throws IOException {
        while (true) {
            System.out.print("Дата рождения (yyyy-MM-dd): ");
            String value = reader.readLine();
            if (value == null) continue;
            if (value.trim().isEmpty()) {
                System.err.println("Ошибка: дата рождения не может быть пустой");
                continue;
            }
            try {
                LocalDate date = LocalDate.parse(value.trim());
                if (date.isAfter(LocalDate.now())) {
                    System.err.println("Ошибка: дата не может быть в будущем");
                    continue;
                }
                if (date.isBefore(LocalDate.now().minusYears(150))) {
                    System.err.println("Ошибка: слишком большой возраст (более 150 лет)");
                    continue;
                }
                return date;
            } catch (DateTimeParseException e) {
                System.err.println("Ошибка: '" + value + "' не соответствует формату yyyy-MM-dd");
            }
        }
    }

    public Long readOptionalWeight() throws IOException {
        while (true) {
            System.out.print("Вес (целое число > 0, пустая строка = null): ");
            String value = reader.readLine();
            if (value == null || value.trim().isEmpty()) return null;
            try {
                long weight = Long.parseLong(value.trim());
                if (weight <= 0) {
                    System.err.println("Ошибка: вес должен быть больше 0");
                    continue;
                }
                if (weight > 500) {
                    System.err.println("Ошибка: вес не может быть больше 500 кг");
                    continue;
                }
                return weight;
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: '" + value + "' не является целым числом");
            }
        }
    }

    public UnitOfMeasure readUnitOfMeasure() throws IOException {
        while (true) {
            System.out.print("Единица измерения (" + UnitOfMeasure.getAvailableValues() + ", пустая строка = null): ");
            String value = reader.readLine();
            if (value == null || value.trim().isEmpty()) return null;
            try {
                return UnitOfMeasure.valueOf(value.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.err.println("Ошибка: '" + value + "' недопустимое значение. Доступны: " + UnitOfMeasure.getAvailableValues());
            }
        }
    }

    public Country readOptionalNationality() throws IOException {
        while (true) {
            System.out.print("Национальность (" + Country.getAvailableValues() + ", пустая строка = null): ");
            String value = reader.readLine();
            if (value == null || value.trim().isEmpty()) return null;
            try {
                return Country.valueOf(value.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.err.println("Ошибка: '" + value + "' недопустимое значение. Доступны: " + Country.getAvailableValues());
            }
        }
    }

    // ======================== МЕТОДЫ ДЛЯ РАБОТЫ С ПРОДУКТАМИ ========================

    public Person readPerson() throws IOException {
        Person person = new Person();
        person.setName(readValidatedString("Имя владельца: ", "имя владельца", 100));
        person.setBirthday(readValidatedDate());
        person.setHeight(readValidatedLong("Рост (целое число > 0): ", "рост", 1, 300));
        person.setWeight(readOptionalWeight());
        person.setNationality(readOptionalNationality());
        return person;
    }

    public Person readPersonForFilter() throws IOException {
        Person person = new Person();
        person.setName(readValidatedString("Имя владельца: ", "имя владельца", 100));
        return person;
    }

    public Person readPersonForUpdate() throws IOException {
        Person person = new Person();
        String name = readOptionalString("Имя владельца (пустая строка = оставить): ", 100);
        if (name.isEmpty()) return person;
        person.setName(name);

        String birthdayStr = readOptionalString("Дата рождения (yyyy-MM-dd, пустая строка = оставить): ", 0);
        if (!birthdayStr.isEmpty()) {
            try {
                person.setBirthday(LocalDate.parse(birthdayStr));
            } catch (DateTimeParseException e) {
                System.err.println("Предупреждение: Неверный формат даты");
            }
        }

        String heightStr = readOptionalString("Рост (пустая строка = оставить): ", 0);
        if (!heightStr.isEmpty()) {
            try {
                long height = Long.parseLong(heightStr);
                if (height > 0 && height <= 300) person.setHeight(height);
            } catch (NumberFormatException e) {
                System.err.println("Предупреждение: Неверный формат роста");
            }
        }

        String weightStr = readOptionalString("Вес (пустая строка = оставить): ", 0);
        if (!weightStr.isEmpty()) {
            try {
                long weight = Long.parseLong(weightStr);
                if (weight > 0 && weight <= 500) person.setWeight(weight);
            } catch (NumberFormatException e) {
                System.err.println("Предупреждение: Неверный формат веса");
            }
        }

        String nationalityStr = readOptionalString("Национальность (пустая строка = оставить): ", 0);
        if (!nationalityStr.isEmpty()) {
            try {
                person.setNationality(Country.valueOf(nationalityStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.err.println("Предупреждение: Неверная национальность");
            }
        }

        return person;
    }

    public Product readProduct() throws IOException {
        Product product = new Product();

        product.setName(readValidatedString("Название: ", "название", 255));

        Coordinates coordinates = new Coordinates();
        coordinates.setX(readValidatedDouble("Координата X: ", "координата X", -1000, 1000));
        coordinates.setY(readValidatedFloat("Координата Y: ", "координата Y", -1000, 1000));
        product.setCoordinates(coordinates);

        product.setPrice(readValidatedPrice());

        String partNumber = readOptionalString("Номер детали (пустая строка = null): ", 50);
        if (!partNumber.isEmpty()) {
            product.setPartNumber(partNumber);
        }

        product.setUnitOfMeasure(readUnitOfMeasure());
        product.setOwner(readPerson());

        return product;
    }

    public Product readProductForUpdate() throws IOException {
        Product product = new Product();

        String name = readOptionalString("Название (пустая строка = оставить): ", 255);
        if (!name.isEmpty()) product.setName(name);

        String xStr = readOptionalString("Координата X (пустая строка = оставить): ", 0);
        if (!xStr.isEmpty()) {
            try {
                Coordinates coords = new Coordinates();
                coords.setX(Double.parseDouble(xStr));
                String yStr = readString("Координата Y: ");
                coords.setY(Float.parseFloat(yStr));
                product.setCoordinates(coords);
            } catch (NumberFormatException e) {
                System.err.println("Предупреждение: неверный формат координат");
            }
        }

        String priceStr = readOptionalString("Цена (пустая строка = оставить): ", 0);
        if (!priceStr.isEmpty()) {
            try {
                long price = Long.parseLong(priceStr);
                if (price > 0 && price <= 1_000_000_000) {
                    product.setPrice(price);
                }
            } catch (NumberFormatException e) {
                System.err.println("Предупреждение: неверный формат цены");
            }
        }

        String partNumber = readOptionalString("Номер детали (пустая строка = оставить): ", 50);
        if (!partNumber.isEmpty()) {
            product.setPartNumber(partNumber);
        }

        String uomStr = readOptionalString("Единица измерения (пустая строка = оставить): ", 0);
        if (!uomStr.isEmpty()) {
            try {
                product.setUnitOfMeasure(UnitOfMeasure.valueOf(uomStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.err.println("Предупреждение: Некорректная единица измерения");
            }
        }

        Person owner = readPersonForUpdate();
        if (owner.getName() != null) product.setOwner(owner);

        return product;
    }

    public String readString(String prompt) throws IOException {
        System.out.print(prompt);
        String line = reader.readLine();
        return line == null ? "" : line;
    }
}