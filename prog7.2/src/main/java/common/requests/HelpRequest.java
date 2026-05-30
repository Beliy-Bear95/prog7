package common.requests;

/**
 * Запрос на получение справки.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class HelpRequest extends Request {

    private static final long serialVersionUID = 1L;

    public HelpRequest() {
        super("help");
    }
}