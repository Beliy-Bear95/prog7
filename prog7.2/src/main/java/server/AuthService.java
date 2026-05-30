package server;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Logger;

/**
 * Сервис для авторизации и регистрации пользователей.
 * Использует SHA-1 для хэширования паролей (согласно варианту).
 *
 * @author Ёшин Игорь Львович
 * @version 1.0
 */
public class AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());
    private static final String SALT = "lab7_salt_2024";

    private final DatabaseService dbService;

    public AuthService(DatabaseService dbService) {
        this.dbService = dbService;
    }

    /**
     * Хэширование пароля с использованием SHA-1.
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            String saltedPassword = password + SALT;
            byte[] hash = md.digest(saltedPassword.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-1 algorithm not found", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Валидация логина.
     */
    public static boolean isValidLogin(String login) {
        if (login == null || login.trim().isEmpty()) return false;
        if (login.length() < 3 || login.length() > 50) return false;
        return login.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * Валидация пароля.
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) return false;
        if (password.length() < 4 || password.length() > 100) return false;
        return true;
    }

    /**
     * Регистрация нового пользователя.
     */
    public boolean register(String login, String password) {
        if (!isValidLogin(login)) {
            LOGGER.warning("Invalid login: " + login);
            return false;
        }
        if (!isValidPassword(password)) {
            LOGGER.warning("Invalid password for: " + login);
            return false;
        }

        String passwordHash = hashPassword(password);
        return dbService.registerUser(login, passwordHash);
    }

    /**
     * Авторизация пользователя.
     */
    public boolean authenticate(String login, String password) {
        if (!isValidLogin(login)) {
            return false;
        }
        if (!isValidPassword(password)) {
            return false;
        }

        String passwordHash = hashPassword(password);
        return dbService.authenticateUser(login, passwordHash);
    }
}