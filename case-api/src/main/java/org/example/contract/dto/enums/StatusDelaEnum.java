package org.example.contract.dto.enums;

public enum StatusDelaEnum {
    IN_PROGRESS,           // Расследуется - доступ регулируется (индекс 0)
    CLOSED,                // Закрыто - доступ регулируется (индекс 1)
    ARCHIVED               // Архив - доступ всем (индекс 2)
}
