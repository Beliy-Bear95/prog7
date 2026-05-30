package common.requests;

/**
 * Запрос на очистку коллекции.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class ClearRequest extends Request {

    private static final long serialVersionUID = 1L;

    public ClearRequest() {
        super("clear");
    }
}