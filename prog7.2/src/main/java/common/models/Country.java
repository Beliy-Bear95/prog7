package common.models;

import java.io.Serializable;

/**
 * Перечисление стран.
 *
 * @author Ёшин Игорь Львович
 * @version 3.0
 */
public enum Country implements Serializable {
    UNITED_KINGDOM,
    GERMANY,
    SOUTH_KOREA;

    private static final long serialVersionUID = 1L;

    public static String getAvailableValues() {
        StringBuilder sb = new StringBuilder();
        for (Country country : values()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(country.name());
        }
        return sb.toString();
    }
}