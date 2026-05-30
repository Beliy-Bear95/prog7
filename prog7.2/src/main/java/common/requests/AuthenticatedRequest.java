package common.requests;

import java.io.Serializable;

/**
 * Обёртка для запроса с авторизационными данными.
 * Отправляется клиентом после успешной авторизации.
 *
 * @author Ёшин Игорь Львович
 * @version 1.0
 */
public class AuthenticatedRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Request request;
    private final String login;
    private final String password;

    public AuthenticatedRequest(Request request, String login, String password) {
        this.request = request;
        this.login = login;
        this.password = password;
    }

    public Request getRequest() {
        return request;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "AuthenticatedRequest{login='" + login + "', request=" + request.getCommandName() + "}";
    }
}