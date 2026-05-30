package common.requests;

import common.models.Product;

/**
 * Запрос на обновление продукта.
 * @author Ёшин Игорь Львович
 * @version 6.2
 */
public class UpdateRequest extends Request {

    private static final long serialVersionUID = 1L;

    private final long id;
    private final Product product;

    public UpdateRequest(long id, Product product) {
        super("update");
        this.id = id;
        this.product = product;
    }

    public long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }
}