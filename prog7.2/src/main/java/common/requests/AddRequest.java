package common.requests;

import common.models.Product;
import java.io.Serializable;

/**
 * Запрос на добавление продукта.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class AddRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final Product product;

    public AddRequest(Product product) {
        super("add");
        this.product = product;
    }

    public Product getProduct() {
        return product;
    }
}