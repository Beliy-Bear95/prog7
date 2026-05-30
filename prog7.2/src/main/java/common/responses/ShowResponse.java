package common.responses;

import common.models.Product;
import java.io.Serializable;
import java.util.List;

public class ShowResponse extends Response {

    private static final long serialVersionUID = 1L;

    private final List<Product> products;
    private final int totalCount;

    public ShowResponse(List<Product> products, int totalCount) {
        super(true, "Элементы коллекции");
        this.products = products;
        this.totalCount = totalCount;
    }

    public List<Product> getProducts() {
        return products;
    }

    public int getTotalCount() {
        return totalCount;
    }

    @Override
    public String getMessage() {
        StringBuilder sb = new StringBuilder();
        if (products.isEmpty()) {
            return "Коллекция пуста";
        }
        sb.append("=== Элементы коллекции ===\n");
        for (int i = 0; i < products.size(); i++) {
            sb.append("\n[").append(i + 1).append("]\n");
            sb.append(products.get(i).toString()).append("\n");
        }
        sb.append("\nВсего элементов: ").append(totalCount);
        return sb.toString();
    }
}