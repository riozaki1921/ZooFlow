package ru.zoo.zooflow.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "process_logs")
public class ProcessLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String article;

    @Enumerated(EnumType.STRING)
    private LogStatus status; // SUCCESS или ERROR

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private LocalDateTime createdAt = LocalDateTime.now();

    // Конструкторы, геттеры и сеттеры (или используй Lombok @Data, если он есть)
    public ProcessLog() {}
    public ProcessLog(String article, LogStatus status, String errorMessage) {
        this.article = article;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public enum LogStatus { SUCCESS, ERROR }
}