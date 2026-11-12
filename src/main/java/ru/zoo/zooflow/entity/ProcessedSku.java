package ru.zoo.zooflow.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "processed_skus")
public class ProcessedSku {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String article;

    private LocalDateTime processedAt = LocalDateTime.now();

    public ProcessedSku() {}
    public ProcessedSku(String article) {
        this.article = article;
    }
}