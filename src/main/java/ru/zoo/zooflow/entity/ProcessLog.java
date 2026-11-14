package ru.zoo.zooflow.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Сущность "Журнал обработки" (Audit Log / Observability).
 * <p>
 * Назначение: Обеспечение наблюдаемости (Observability) за процессом.
 * В отличие от {@link ProcessedSku}, сюда записываются ВСЕ попытки обработки
 * (как успешные, так и упавшие с ошибкой).
 * <p>
 * Позволяет владельцу бизнеса (или разработчику) через pgAdmin увидеть:
 * 1. Сколько товаров было обработано за сессию.
 * 2. Какие товары упали с ошибкой.
 * 3. Текст конкретной ошибки (например, "Timeout OpenAI API").
 */
@Entity
@Table(name = "process_logs")
public class ProcessLog {

    /**
     * Уникальный идентификатор записи (Primary Key).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Артикул товара, который обрабатывался.
     */
    private String article;

    /**
     * Статус обработки: SUCCESS (успех) или ERROR (ошибка).
     * Используется @Enumerated(EnumType.STRING), чтобы в базу сохранялась
     * строка "SUCCESS"/"ERROR", а не числа 0/1 (для читаемости).
     */
    @Enumerated(EnumType.STRING)
    private LogStatus status;

    /**
     * Текст ошибки (если статус ERROR).
     * Имеет тип TEXT в базе данных, чтобы вместить длинные Java stack traces
     * (обычный VARCHAR(255) может обрезать ошибку).
     */
    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * Время создания записи в логе.
     * Устанавливается автоматически в момент создания Java-объекта.
     */
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Пустой конструктор.
     * ОБЯЗАТЕЛЕН для корректной работы Hibernate (JPA).
     */
    public ProcessLog() {}

    /**
     * Удобный конструктор для логирования.
     * @param article артикул товара.
     * @param status результат обработки (SUCCESS/ERROR).
     * @param errorMessage текст ошибки (передается null, если статус SUCCESS).
     */
    public ProcessLog(String article, LogStatus status, String errorMessage) {
        this.article = article;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    /**
     * Перечисление возможных статусов обработки.
     */
    public enum LogStatus {
        SUCCESS,
        ERROR
    }
}