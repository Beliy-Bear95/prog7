package common.requests;

/**
 * Запрос на получение информации о коллекции.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class InfoRequest extends Request {

    private static final long serialVersionUID = 1L;

    public InfoRequest() {
        super("info");
    }
}