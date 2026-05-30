package common.requests;

/**
 * Запрос на завершение работы клиента.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class ExitRequest extends Request {

    private static final long serialVersionUID = 1L;

    public ExitRequest() {
        super("exit");
    }
}