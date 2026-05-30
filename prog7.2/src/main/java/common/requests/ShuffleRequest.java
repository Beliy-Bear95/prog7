package common.requests;

/**
 * Запрос на перемешивание коллекции.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class ShuffleRequest extends Request {

    private static final long serialVersionUID = 1L;

    public ShuffleRequest() {
        super("shuffle");
    }
}