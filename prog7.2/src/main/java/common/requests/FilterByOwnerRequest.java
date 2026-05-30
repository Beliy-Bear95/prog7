package common.requests;

import common.models.Person;

/**
 * Запрос на фильтрацию по владельцу.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class FilterByOwnerRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final Person owner;

    public FilterByOwnerRequest(Person owner) {
        super("filter_by_owner");
        this.owner = owner;
    }

    public Person getOwner() {
        return owner;
    }
}