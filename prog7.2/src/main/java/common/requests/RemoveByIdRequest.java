package common.requests;

/**
 * Запрос на удаление продукта по ID.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class RemoveByIdRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final long id;

    public RemoveByIdRequest(long id) {
        super("remove_by_id");
        this.id = id;
    }

    public long getId() {
        return id;
    }
}