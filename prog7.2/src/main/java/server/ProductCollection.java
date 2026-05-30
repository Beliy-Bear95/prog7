package server;

import common.models.Product;
import common.models.Person;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Синхронизированная коллекция продуктов.
 * Все методы модификации синхронизированы для потокобезопасности.
 *
 * @author Ёшин Игорь Львович
 * @version 2.0
 */
public class ProductCollection {

    private final Stack<Product> stack;
    private final ZonedDateTime initializationDate;
    private final Map<Long, String> productOwners;

    public ProductCollection() {
        this.stack = new Stack<>();
        this.initializationDate = ZonedDateTime.now();
        this.productOwners = new HashMap<>();
    }

    public synchronized void add(Product product, String ownerLogin) {
        stack.push(product);
        productOwners.put(product.getId(), ownerLogin);
        product.setCreatedBy(ownerLogin);
    }

    public synchronized List<Product> getAll() {
        return new ArrayList<>(stack);
    }

    public synchronized int size() {
        return stack.size();
    }

    public synchronized boolean isEmpty() {
        return stack.isEmpty();
    }

    public synchronized void clear() {
        stack.clear();
        productOwners.clear();
    }

    public synchronized Product findById(long id) {
        for (Product p : stack) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public synchronized boolean isOwner(long id, String login) {
        String owner = productOwners.get(id);
        return owner != null && owner.equals(login);
    }

    public synchronized boolean removeById(long id) {
        Stack<Product> temp = new Stack<>();
        boolean found = false;

        while (!stack.isEmpty()) {
            Product p = stack.pop();
            if (p.getId() == id && !found) {
                found = true;
                productOwners.remove(id);
                continue;
            }
            temp.push(p);
        }

        while (!temp.isEmpty()) {
            stack.push(temp.pop());
        }

        return found;
    }

    public synchronized boolean updateById(long id, Product newProduct) {
        Stack<Product> temp = new Stack<>();
        boolean found = false;

        while (!stack.isEmpty()) {
            Product p = stack.pop();
            if (p.getId() == id && !found) {
                newProduct.setId(id);
                newProduct.setCreationDate(p.getCreationDate());
                newProduct.setCreatedBy(p.getCreatedBy());
                temp.push(newProduct);
                found = true;
            } else {
                temp.push(p);
            }
        }

        while (!temp.isEmpty()) {
            stack.push(temp.pop());
        }

        return found;
    }

    public synchronized boolean addIfMax(Product product, String ownerLogin) {
        if (stack.isEmpty()) {
            add(product, ownerLogin);
            return true;
        }

        Product max = getMax();
        if (product.isGreaterThan(max)) {
            add(product, ownerLogin);
            return true;
        }
        return false;
    }

    public synchronized int removeGreater(Product threshold) {
        Stack<Product> temp = new Stack<>();
        int removedCount = 0;
        List<Long> removedIds = new ArrayList<>();

        while (!stack.isEmpty()) {
            Product p = stack.pop();
            if (p.compareTo(threshold) > 0) {
                removedCount++;
                removedIds.add(p.getId());
            } else {
                temp.push(p);
            }
        }

        for (Long id : removedIds) {
            productOwners.remove(id);
        }

        while (!temp.isEmpty()) {
            stack.push(temp.pop());
        }

        return removedCount;
    }

    public synchronized Product getMax() {
        if (stack.isEmpty()) return null;
        return Collections.max(stack);
    }

    public synchronized List<Product> filterByOwner(Person owner) {
        return stack.stream()
                .filter(p -> p.getOwner() != null && p.getOwner().equals(owner))
                .collect(Collectors.toList());
    }

    public synchronized List<Product> filterLessThanOwner(Person owner) {
        return stack.stream()
                .filter(p -> p.getOwner() != null && p.getOwner().compareTo(owner) < 0)
                .collect(Collectors.toList());
    }

    public synchronized List<Product> filterGreaterThanPartNumber(String partNumber) {
        return stack.stream()
                .filter(p -> p.getPartNumber() != null && p.getPartNumber().compareTo(partNumber) > 0)
                .collect(Collectors.toList());
    }

    public synchronized void shuffle() {
        List<Product> list = new ArrayList<>(stack);
        Collections.shuffle(list);
        stack.clear();
        for (Product p : list) {
            stack.push(p);
        }
    }

    public synchronized Stack<Product> getStack() {
        return stack;
    }

    public ZonedDateTime getInitializationDate() {
        return initializationDate;
    }
}