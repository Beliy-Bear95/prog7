package common.requests;

import common.models.Product;

/**
 * Запрос на удаление всех элементов, превышающих заданный.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class RemoveGreaterRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final Product threshold;

    public RemoveGreaterRequest(Product threshold) {
        super("remove_greater");
        this.threshold = threshold;
    }

    public Product getThreshold() {
        return threshold;
    }
}