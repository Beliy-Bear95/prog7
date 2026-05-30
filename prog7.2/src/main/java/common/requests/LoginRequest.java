package common.requests;

import java.io.Serializable;

/**
 * Запрос на авторизацию пользователя.
 *
 * @author Ёшин Игорь Львович
 * @version 1.0
 */
public class LoginRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final String login;
    private final String password;

    public LoginRequest(String login, String password) {
        super("login");
        this.login = login;
        this.password = password;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "LoginRequest{login='" + login + "'}";
    }
}