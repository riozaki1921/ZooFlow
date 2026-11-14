package ru.zoo.zooflow.integration.image;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.zoo.zooflow.domain.ExcelProduct;

import java.util.ArrayList;
import java.util.List;

@Service
public class ImageFetcherService {
    private static final Logger log = LoggerFactory.getLogger(ImageFetcherService.class);

    public List<String> fetchImages(ExcelProduct product) {
        log.info("🖼️ Ищу фотографии для товара: {} ({})", product.article(), product.warehouseName());

        List<String> imageUrls = new ArrayList<>();

        // В реальности тут должна быть логика поиска URL по названию.
        // Для теста мы жестко задаем URL страницы поставщика (miska.ru), которую мы разбирали.
        // Если у тебя есть прямой URL товара, ты можешь передавать его сюда.
        String supplierUrl = "https://miska.ru/catalog/sirius_sukhoy_korm_dlya_koshek_losos_i_ris/";

        try {
            // 1. Скачиваем HTML страницы
            Document doc = Jsoup.connect(supplierUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .timeout(10000)
                    .get();

            // 2. Ищем картинки. 
            // На сайте miska.ru картинки лежат в блоке .product-for a
            Elements imgElements = doc.select(".product-for a");

            for (Element img : imgElements) {
                // Достаем ссылку из атрибута href (оригинал) или src
                String src = img.attr("href");
                if (src.isEmpty()) {
                    src = img.attr("src");
                }

                // Если ссылка относительная (начинается с /), делаем её абсолютной
                if (src.startsWith("/")) {
                    src = "https://miska.ru" + src;
                }

                // Фильтруем мусор (иконки, логотипы)
                if (src.contains(".jpg") || src.contains(".png") || src.contains(".webp")) {
                    if (!imageUrls.contains(src)) {
                        imageUrls.add(src);
                    }
                }
            }

            if (imageUrls.isEmpty()) {
                log.warn("На странице не найдено картинок по заданным селекторам.");
            } else {
                log.info("✅ Найдено {} картинок для артикула {}", imageUrls.size(), product.article());
            }

        } catch (Exception e) {
            log.error("Ошибка при парсинге картинок для {}: {}", product.article(), e.getMessage());
        }

        // 3. Если картинок не нашли — ставим красивую заглушку
        if (imageUrls.isEmpty()) {
            String placeholder = "https://placehold.co/600x600/png?text=No+Image+" + product.article();
            imageUrls.add(placeholder);
            log.info("Установлена заглушка для артикула {}", product.article());
        }

        // Ограничиваем количество картинок (например, первые 5), чтобы не перегружать карточку
        return imageUrls.stream().limit(5).toList();
    }
}