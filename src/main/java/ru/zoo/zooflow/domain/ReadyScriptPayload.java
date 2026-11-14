package ru.zoo.zooflow.domain;

import java.util.List;

public record ReadyScriptPayload(
        String article,          // Артикул
        String title,            // Название
        double cost,             // Цена (Закупочная и ЗКЦ)
        String description,      // Описание (от ИИ)
        String composition,      // Состав (от ИИ)
        String meta_title,       // SEO Заголовок
        String meta_description, // SEO Описание
        String meta_keywords,    // SEO Ключевые слова
        int category_id,         // ID категории (из Dictionary)
        int brand_id,            // ID бренда (из Dictionary)
        int step,// Шаг корзины (1 или 14(половина от количества паучей))
        List<String> images
) {}