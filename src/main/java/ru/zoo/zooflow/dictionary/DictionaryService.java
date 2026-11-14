package ru.zoo.zooflow.dictionary;

import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class DictionaryService {

    // Словарь категорий (Название -> ID)
    // ВОЗЬМУ НАПРЯМУЮ С САЙТА
    private static final Map<String, Integer> CATEGORIES = Map.of(
            "Сухой корм для кошек", 266,
            "Влажный корм для кошек", 267,
            "Сухой корм для собак", 118,
            "Влажный корм для собак", 119
    );

    // Словарь брендов (Название -> ID)
    private static final Map<String, Integer> BRANDS = Map.of(
            "SIRIUS", 311,
            "Royal Canin", 94
    );

    /**
     * Возвращает ID категории. Если не нашли — возвращает 0 (или дефолтную категорию).
     */
    public int getCategoryId(String categoryName) {
        return CATEGORIES.getOrDefault(categoryName, 266); // 266 - как запасной вариант
    }

    /**
     * Возвращает ID бренда. Если не нашли — возвращает 0.
     */
    public int getBrandId(String brandName) {
        return BRANDS.getOrDefault(brandName, 311); // 311 - как запасной вариант
    }
}