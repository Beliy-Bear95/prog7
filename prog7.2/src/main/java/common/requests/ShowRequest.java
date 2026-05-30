package common.requests;

/**
 * Запрос на показ всех элементов.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class ShowRequest extends Request {

    private static final long serialVersionUID = 1L;

    public ShowRequest() {
        super("show");
    }
}