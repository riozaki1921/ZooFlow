package ru.zoo.zooflow.domain;

public record ExcelProduct(
        String article,         // Артикул
        String warehouseName,   // Складское название (сырье для ИИ)
        double price            // Цена
) {}