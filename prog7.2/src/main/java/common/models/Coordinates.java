package common.models;

import java.io.Serializable;

/**
 * Класс, представляющий координаты продукта.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public class Coordinates implements Serializable {

    private static final long serialVersionUID = 1L;

    private double x;
    private float y;

    public Coordinates() {}

    public Coordinates(double x, float y) {
        this.x = x;
        this.y = y;
    }

    public Coordinates(Coordinates other) {
        this.x = other.x;
        this.y = other.y;
    }

    public double getX() { return x; }
    public float getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(float y) { this.y = y; }

    @Override
    public String toString() {
        return String.format("(%.2f, %.2f)", x, y);
    }
}