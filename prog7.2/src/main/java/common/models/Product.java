package common.models;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Product implements Comparable<Product>, Serializable {

    private static final long serialVersionUID = 2L; // Изменена версия

    private long id;
    private String name;
    private Coordinates coordinates;
    private ZonedDateTime creationDate;
    private Long price;
    private String partNumber;
    private UnitOfMeasure unitOfMeasure;
    private Person owner;
    private String createdBy; // НОВОЕ ПОЛЕ - владелец объекта в БД

    public Product() {
        this.creationDate = ZonedDateTime.now();
    }

    // Геттеры и сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }

    public ZonedDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(ZonedDateTime creationDate) { this.creationDate = creationDate; }

    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }

    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) { this.partNumber = partNumber; }

    public UnitOfMeasure getUnitOfMeasure() { return unitOfMeasure; }
    public void setUnitOfMeasure(UnitOfMeasure unitOfMeasure) { this.unitOfMeasure = unitOfMeasure; }

    public Person getOwner() { return owner; }
    public void setOwner(Person owner) { this.owner = owner; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    @Override
    public int compareTo(Product other) {
        int priceCompare = this.price.compareTo(other.price);
        if (priceCompare != 0) return priceCompare;
        int nameCompare = this.name.compareTo(other.name);
        if (nameCompare != 0) return nameCompare;
        return Long.compare(this.id, other.id);
    }

    public boolean isGreaterThan(Product other) {
        return this.price > other.price;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        return String.format(
                "Product {\n" +
                        "  id: %d\n" +
                        "  name: '%s'\n" +
                        "  coordinates: %s\n" +
                        "  creationDate: %s\n" +
                        "  price: %d\n" +
                        "  partNumber: %s\n" +
                        "  unitOfMeasure: %s\n" +
                        "  owner: %s\n" +
                        "  createdBy: %s\n" +
                        "}",
                id, name, coordinates, creationDate.format(formatter),
                price, partNumber != null ? partNumber : "null",
                unitOfMeasure != null ? unitOfMeasure.name() : "null",
                owner != null ? owner.getName() : "null",
                createdBy != null ? createdBy : "null"
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}