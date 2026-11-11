package ru.zoo.automator.pipeline;

import ru.zoo.automator.domain.RawProduct;
import ru.zoo.automator.parser.HtmlParser;

public class Main {
    public static void main(String[] args) {
        // Создаем экземпляр нашего парсера
        HtmlParser parser = new HtmlParser();

        // Ссылка на страницу, которую мы хотим протестировать.
        // Для теста я взял страницу с документацией JSoup (там есть заголовки).

        String testUrl = "https://miska.ru/catalog/sirius_sukhoy_korm_dlya_koshek_losos_i_ris/";

        try {
            // Запускаем парсинг
            RawProduct product = parser.parse(testUrl);

            // Выводим результат в консоль, чтобы убедиться, что всё работает
            System.out.println("\n=================================");
            System.out.println("--- РЕЗУЛЬТАТ РАБОТЫ ПАРСЕРА ---");
            System.out.println("Ссылка: " + product.url());
            System.out.println("Название: " + product.title());
            System.out.println("Описание: " + product.description());
            System.out.println("=================================\n");

        } catch (Exception e) {
            // Если интернет пропал или сайт упал — мы не вылетаем с ошибкой, а красиво ловим её
            System.err.println("Ошибка при парсинге: " + e.getMessage());
        }
    }
}