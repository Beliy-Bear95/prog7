package common.models;

import java.io.Serializable;

/**
 * Перечисление единиц измерения продуктов.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public enum UnitOfMeasure implements Serializable {
    KILOGRAMS,
    CENTIMETERS,
    PCS,
    GRAMS,
    MILLIGRAMS;

    private static final long serialVersionUID = 1L;

    public static String getAvailableValues() {
        StringBuilder sb = new StringBuilder();
        for (UnitOfMeasure uom : values()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(uom.name());
        }
        return sb.toString();
    }
}