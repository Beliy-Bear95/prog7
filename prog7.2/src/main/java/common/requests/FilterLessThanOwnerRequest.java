package common.requests;

import common.models.Person;

/**
 * Запрос на фильтрацию элементов, у которых владелец меньше заданного.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class FilterLessThanOwnerRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final Person owner;

    public FilterLessThanOwnerRequest(Person owner) {
        super("filter_less_than_owner");
        this.owner = owner;
    }

    public Person getOwner() {
        return owner;
    }
}