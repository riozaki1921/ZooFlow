package ru.zoo.zooflow.domain;

public record AiGeneratedData(
        String title,            // Название товара по шаблону
        String shortDescription, // Краткое описание (до 200 символов)
        String fullDescription,  // Полное HTML-описание
        String composition,      // Состав продукта
        String seoKeywords,      // Ключевые слова для SEO
        String category,         // Категория (пока строкой)
        String brand             // Бренд (пока строкой)
) {}