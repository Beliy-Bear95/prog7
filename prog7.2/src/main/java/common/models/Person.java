package common.models;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Класс, представляющий владельца продукта.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private LocalDate birthday;
    private long height;
    private Long weight;
    private Country nationality;

    public Person() {}

    public Person(Person other) {
        this.name = other.name;
        this.birthday = other.birthday;
        this.height = other.height;
        this.weight = other.weight;
        this.nationality = other.nationality;
    }

    public String getName() { return name; }
    public LocalDate getBirthday() { return birthday; }
    public long getHeight() { return height; }
    public Long getWeight() { return weight; }
    public Country getNationality() { return nationality; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя владельца не может быть null или пустым");
        }
        this.name = name;
    }
    public void setBirthday(LocalDate birthday) {
        if (birthday == null) {
            throw new IllegalArgumentException("Дата рождения не может быть null");
        }
        this.birthday = birthday;
    }
    public void setHeight(long height) {
        if (height <= 0) {
            throw new IllegalArgumentException("Рост должен быть больше 0");
        }
        this.height = height;
    }
    public void setWeight(Long weight) {
        if (weight != null && weight <= 0) {
            throw new IllegalArgumentException("Вес должен быть больше 0");
        }
        this.weight = weight;
    }
    public void setNationality(Country nationality) {
        this.nationality = nationality;
    }

    public int compareTo(Person other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return String.format(
                "Person{name='%s', birthday=%s, height=%d, weight=%s, nationality=%s}",
                name, birthday != null ? birthday.format(formatter) : "null",
                height, weight != null ? weight : "null",
                nationality != null ? nationality.name() : "null"
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(name, person.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}