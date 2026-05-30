package common.requests;

import java.io.Serializable;

/**
 * Запрос на регистрацию нового пользователя.
 *
 * @author Ёшин Игорь Львович
 * @version 1.0
 */
public class RegisterRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final String login;
    private final String password;

    public RegisterRequest(String login, String password) {
        super("register");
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
        return "RegisterRequest{login='" + login + "'}";
    }
}