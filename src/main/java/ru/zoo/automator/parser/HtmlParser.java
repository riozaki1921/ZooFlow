package ru.zoo.automator.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.zoo.automator.domain.RawProduct;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HtmlParser {
    private static final Logger log = LoggerFactory.getLogger(HtmlParser.class);

    public RawProduct parse(String url) throws IOException {
        log.info("Начинаю парсить страницу: {}", url);

        // Скачиваем страницу
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .timeout(15000) // Увеличил таймаут до 15 секунд на всякий случай
                .get();

        // 1. ПАРСИМ НАЗВАНИЕ (ищем тег h1)
        String title = doc.select("h1").text();
        if (title.isEmpty()) title = "Название не найдено";

        // 3. ПАРСИМ ОПИСАНИЕ (ищем div с классом product-item__description)
        String description = doc.select("div.product-item__description").text();
        if (description.isEmpty()) description = "Описание не найдено";


        log.info("Успешно распарсен товар: '{}'. Цена: '{}'", title);

        return new RawProduct(url, title, description);
    }
}