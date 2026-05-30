package utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Класс для валидации пользовательского ввода.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class InputValidator {

    /**
     * Парсит целое число.
     *
     * @param input строка для парсинга
     * @param fieldName имя поля (для сообщения об ошибке)
     * @return распарсенное значение
     * @throws NumberFormatException если ввод некорректен
     */
    public static long parseLong(String input, String fieldName) throws NumberFormatException {
        try {
            return Long.parseLong(input.trim());
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Поле '" + fieldName +
                    "' должно быть целым числом. Введено: " + input);
        }
    }

    /**
     * Парсит целое число с проверкой положительности.
     *
     * @param input строка для парсинга
     * @param fieldName имя поля
     * @param allowNull разрешено ли null
     * @return распарсенное значение или null
     * @throws IllegalArgumentException если значение не положительное
     */
    public static Long parsePositiveLong(String input, String fieldName, boolean allowNull) {
        if (allowNull && (input == null || input.trim().isEmpty())) {
            return null;
        }

        try {
            long value = Long.parseLong(input.trim());
            if (value <= 0) {
                throw new IllegalArgumentException("Поле '" + fieldName +
                        "' должно быть больше 0. Введено: " + value);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле '" + fieldName +
                    "' должно быть целым числом. Введено: " + input);
        }
    }

    /**
     * Парсит double.
     *
     * @param input строка для парсинга
     * @param fieldName имя поля
     * @return распарсенное значение
     */
    public static double parseDouble(String input, String fieldName) {
        try {
            return Double.parseDouble(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле '" + fieldName +
                    "' должно быть числом с плавающей точкой. Введено: " + input);
        }
    }

    /**
     * Парсит float.
     *
     * @param input строка для парсинга
     * @param fieldName имя поля
     * @return распарсенное значение
     */
    public static float parseFloat(String input, String fieldName) {
        try {
            return Float.parseFloat(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле '" + fieldName +
                    "' должно быть числом с плавающей точкой. Введено: " + input);
        }
    }

    /**
     * Парсит дату.
     *
     * @param input строка для парсинга (формат: yyyy-MM-dd)
     * @param fieldName имя поля
     * @return распарсенная дата
     */
    public static LocalDate parseDate(String input, String fieldName) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле '" + fieldName + "' не может быть пустым");
        }

        try {
            return LocalDate.parse(input.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Поле '" + fieldName +
                    "' должно быть в формате yyyy-MM-dd. Введено: " + input);
        }
    }

    /**
     * Парсит enum.
     *
     * @param input строка для парсинга
     * @param enumClass класс enum
     * @param fieldName имя поля
     * @return значение enum или null
     */
    public static <T extends Enum<T>> T parseEnum(String input, Class<T> enumClass,
                                                  String fieldName, boolean allowNull) {
        if (allowNull && (input == null || input.trim().isEmpty())) {
            return null;
        }

        try {
            return Enum.valueOf(enumClass, input.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Поле '" + fieldName +
                    "' должно быть одним из: " + getEnumValues(enumClass) +
                    ". Введено: " + input);
        }
    }

    /**
     * Возвращает строку со всеми значениями enum.
     */
    private static <T extends Enum<T>> String getEnumValues(Class<T> enumClass) {
        StringBuilder sb = new StringBuilder();
        for (T value : enumClass.getEnumConstants()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(value.name());
        }
        return sb.toString();
    }

    /**
     * Валидирует строку (не null и не пустая).
     *
     * @param input строка для проверки
     * @param fieldName имя поля
     * @return строку
     */
    public static String validateNonEmptyString(String input, String fieldName) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле '" + fieldName +
                    "' не может быть null или пустым");
        }
        return input.trim();
    }
}