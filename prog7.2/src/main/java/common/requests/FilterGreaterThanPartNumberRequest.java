package common.requests;

/**
 * Запрос на фильтрацию элементов с partNumber больше заданного.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class FilterGreaterThanPartNumberRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final String partNumber;

    public FilterGreaterThanPartNumberRequest(String partNumber) {
        super("filter_greater_than_part_number");
        this.partNumber = partNumber;
    }

    public String getPartNumber() {
        return partNumber;
    }
}