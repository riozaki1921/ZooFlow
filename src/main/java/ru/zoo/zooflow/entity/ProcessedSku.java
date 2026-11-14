package ru.zoo.zooflow.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Сущность "Реестр обработанных артикулов" (Idempotency Registry).
 * <p>
 * Назначение: Защита от повторной обработки товаров и экономия ресурсов (токенов ИИ).
 * Перед тем как отправить товар в нейросеть, {@code PipelineService} проверяет наличие
 * артикула в этой таблице. Если запись существует — товар пропускается.
 * <p>
 * Важное правило: В эту таблицу попадают ТОЛЬКО успешно обработанные товары.
 * Если товар упал с ошибкой, он сюда не записывается, чтобы при следующем
 * запуске программы его можно было обработать снова.
 */
@Entity
@Table(name = "processed_skus")
public class ProcessedSku {

    /**
     * Уникальный идентификатор записи (Primary Key).
     * Генерируется базой данных автоматически (PostgreSQL: BIGSERIAL).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Артикул товара (SKU).
     * Имеет ограничение UNIQUE, чтобы база данных физически не позволила
     * записать один и тот же артикул дважды.
     */
    @Column(unique = true, nullable = false)
    private String article;

    /**
     * Дата и время успешной обработки товара.
     * Устанавливается автоматически в момент создания Java-объекта.
     */
    private LocalDateTime processedAt = LocalDateTime.now();

    /**
     * Пустой конструктор.
     * ОБЯЗАТЕЛЕН для корректной работы Hibernate (JPA) при чтении данных из БД.
     */
    public ProcessedSku() {}

    /**
     * Удобный конструктор для бизнес-логики.
     * @param article артикул, который был успешно обработан.
     */
    public ProcessedSku(String article) {
        this.article = article;
    }
}