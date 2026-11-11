package ru.zoo.automator.domain;

/**
 * Класс-рекорд для хранения сырых данных, полученных с сайта поставщика.
 */
public record RawProduct(
        String url,         // Ссылка на товар
        String title,      // Цена
        String description  // Краткое описание (если есть)
) {}
