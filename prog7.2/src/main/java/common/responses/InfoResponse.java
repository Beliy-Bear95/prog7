package common.responses;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class InfoResponse extends Response {

    private static final long serialVersionUID = 1L;

    private final String collectionType;
    private final ZonedDateTime initializationDate;
    private final int size;
    private final long availableIds;
    private final int usedIds;
    private final long nextId;

    public InfoResponse(String collectionType, ZonedDateTime initializationDate,
                        int size, long availableIds, int usedIds, long nextId) {
        super(true, "Информация о коллекции");
        this.collectionType = collectionType;
        this.initializationDate = initializationDate;
        this.size = size;
        this.availableIds = availableIds;
        this.usedIds = usedIds;
        this.nextId = nextId;
    }

    @Override
    public String getMessage() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss z");
        StringBuilder sb = new StringBuilder();
        sb.append("=== Информация о коллекции ===\n");
        sb.append("Тип коллекции: ").append(collectionType).append("\n");
        sb.append("Дата инициализации: ").append(initializationDate.format(formatter)).append("\n");
        sb.append("Количество элементов: ").append(size).append("\n");
        sb.append("=== Состояние ID ===\n");
        sb.append("Занятых ID: ").append(usedIds).append("\n");
        sb.append("Доступно ID: ").append(availableIds).append("\n");
        sb.append("Следующий ID: ").append(nextId).append("\n");
        return sb.toString();
    }
}