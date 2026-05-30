package common.requests;

import common.models.Product;

/**
 * Запрос на добавление элемента, если он больше максимального.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class AddIfMaxRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final Product product;

    public AddIfMaxRequest(Product product) {
        super("add_if_max");
        this.product = product;
    }

    public Product getProduct() {
        return product;
    }
}