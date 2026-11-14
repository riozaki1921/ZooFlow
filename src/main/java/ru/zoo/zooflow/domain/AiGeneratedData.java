package ru.zoo.zooflow.domain;

public record AiGeneratedData(
        String title,
        String shortDescription,
        String fullDescription,
        String composition,
        String seoKeywords,
        String category,
        String brand,
        String petFeatures,
        String animalSize,
        String breed,
        String foodLine,
        String country,
        String compositionFeatures
) {}